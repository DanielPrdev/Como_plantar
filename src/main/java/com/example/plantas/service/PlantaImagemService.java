package com.example.plantas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Coloca em cada planta uma foto DA ESPÉCIE CERTA. Fontes, em ordem:
 *  1) iNaturalist (foto representativa do táxon, achado pelo nome científico EXATO);
 *  2) Wikipédia (miniatura do artigo da espécie).
 * Pimentas que compartilham o mesmo nome científico tentam também o nome comum.
 * Fotos da Wikipédia só são aceitas quando o título da página corresponde ao nome pesquisado.
 * Se não houver foto confiável, fica vazio e a tela mostra o emoji. Roda em segundo plano ao iniciar.
 */
@Component
public class PlantaImagemService implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(PlantaImagemService.class);
    private static final String UA = "oqueplanta/1.0 (projeto academico)";

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final RecomendadorService recomendador;
    private final AtomicInteger errosDeRede = new AtomicInteger();
    private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
        .connectTimeout(Duration.ofSeconds(6)).followRedirects(HttpClient.Redirect.NORMAL).build();

    public PlantaImagemService(JdbcTemplate jdbc, ObjectMapper json, RecomendadorService recomendador) {
        this.jdbc = jdbc;
        this.json = json;
        this.recomendador = recomendador;
    }

    @Override
    public void run(ApplicationArguments args) {
        Thread t = new Thread(this::atualizarFotos, "plantas-imagens");
        t.setDaemon(true);
        t.start();
    }

    void atualizarFotos() {
        try {
            Thread.sleep(6000);   // espera o seeder cadastrar as plantas
            List<Map<String, Object>> plantas = jdbc.queryForList(
                "SELECT id, nome_comum, nome_cientifico, imagem_url FROM plantas "
                    + "WHERE imagem_url IS NULL OR imagem_url = '' OR imagem_url NOT LIKE '%inaturalist%' "
                    + "OR nome_comum LIKE 'Pimenta%' OR nome_comum LIKE 'Pimentão%' ORDER BY id");
            if (plantas.isEmpty()) return;

            log.info("Buscando fotos de {} plantas (iNaturalist/Wikipédia)...", plantas.size());
            Set<String> fotosDePimentas = new HashSet<>();
            int ok = 0, feitas = 0;
            for (Map<String, Object> p : plantas) {
                Long id = ((Number) p.get("id")).longValue();
                String comum = (String) p.get("nome_comum"), cientifico = (String) p.get("nome_cientifico");
                String atual = (String) p.get("imagem_url");

                if (isPimenta(comum)) {
                    String url = buscarFotoPimenta(comum, cientifico, fotosDePimentas);

                    if (url != null && fotosDePimentas.add(chaveImagem(url))) {
                        jdbc.update("UPDATE plantas SET imagem_url = ? WHERE id = ?", url, id);
                        ok++;
                    } else if (atual != null && fotosDePimentas.add(chaveImagem(atual))) {
                        // Mantém a foto cadastrada apenas se ela ainda não estiver em outra pimenta.
                    } else if (atual != null) {
                        jdbc.update("UPDATE plantas SET imagem_url = NULL WHERE id = ?", id);
                    }
                    if (++feitas % 10 == 0) recomendador.limparCache();
                    Thread.sleep(700);
                    continue;
                }

                int errosAntes = errosDeRede.get();
                String url = null;
                if (url == null) url = fotoInaturalist(cientifico);
                if (url == null) url = fotoWikipedia(cientifico, "pt");
                if (url == null) url = fotoWikipedia(cientifico, "en");

                if (url != null) {
                    jdbc.update("UPDATE plantas SET imagem_url = ? WHERE id = ?", url, id);
                    ok++;
                } else if (errosDeRede.get() == errosAntes && atual != null && !atual.contains("inaturalist")) {
                    // Descarta fotos de fontes anteriores que não puderam ser confirmadas pelo nome científico.
                    jdbc.update("UPDATE plantas SET imagem_url = NULL WHERE id = ?", id);
                }
                if (++feitas % 10 == 0) recomendador.limparCache();   // a lista em memória guarda os links
                Thread.sleep(700);                                    // iNaturalist pede no máx. ~100 req/min
            }
            recomendador.limparCache();
            log.info("Fotos atualizadas: {} de {} plantas.", ok, plantas.size());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException e) {
            log.warn("Não foi possível atualizar as fotos das plantas: {}", e.toString());
        }
    }

    private static boolean isPimenta(String nome) {
        if (nome == null) return false;
        String normalizado = nome.toLowerCase(Locale.ROOT);
        return normalizado.startsWith("pimenta") || normalizado.startsWith("pimentão");
    }

    private String buscarFotoPimenta(String comum, String cientifico, Set<String> usadas) {
        List<Supplier<String>> fontes = List.of(
            () -> fotoWikipedia(comum, "pt"),
            () -> fotoWikipedia(comum, "en"),
            () -> fotoInaturalist(cientifico),
            () -> fotoWikipedia(cientifico, "pt"),
            () -> fotoWikipedia(cientifico, "en"));
        for (Supplier<String> fonte : fontes) {
            String url = fonte.get();
            if (url != null && !usadas.contains(chaveImagem(url))) return url;
        }
        return null;
    }

    static String chaveImagem(String url) {
        if (url == null) return "";
        String chave = url.replaceFirst("\\?.*$", "");
        chave = chave.replaceFirst("/thumb/(.+?)/(\\d+px-[^/]+)$", "/$1");
        return chave.replaceFirst("/(square|small|medium|large|original)\\.(jpe?g|png)$", ".$2");
    }

    /* ------------------------------------------------------------ iNaturalist */

    private String fotoInaturalist(String cientifico) {
        for (String candidato : candidatos(cientifico)) {
            try {
                JsonNode resp = get("https://api.inaturalist.org/v1/taxa?per_page=10&is_active=true&q="
                    + enc(candidato.replace(" x ", " \u00D7 ")));
                String foto = escolherFotoInaturalist(resp, candidato);
                if (foto != null) return foto;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            } catch (Exception e) {
                registrarErro("iNaturalist", candidato, e);
            }
        }
        return null;
    }

    /** Nomes a tentar, do mais específico ao mais geral: variedade → espécie → gênero (spp.). */
    static List<String> candidatos(String cientifico) {
        List<String> out = new ArrayList<>();
        if (cientifico == null || cientifico.isBlank()) return out;
        String[] t = cientifico.replace('\u00D7', 'x').trim().split("\\s+");
        if (t.length >= 3 && t[1].equals("x")) {                       // híbrido: Mentha x piperita
            out.add(t[0] + " x " + t[2]);
        } else if (t.length >= 2 && !t[1].matches("spp?\\.?")) {
            if (t.length > 2) out.add(String.join(" ", t));            // Brassica oleracea var. acephala
            out.add(t[0] + " " + t[1]);                                // espécie
        } else {
            out.add(t[0]);                                             // gênero (Amaranthus spp.)
        }
        return out;
    }

    /** Só aceita resultado cujo nome científico seja IGUAL ao procurado e que tenha foto. */
    static String escolherFotoInaturalist(JsonNode resposta, String candidato) {
        for (JsonNode r : resposta.path("results")) {
            if (!norm(r.path("name").asText("")).equals(norm(candidato))) continue;
            JsonNode foto = r.path("default_photo");
            String url = foto.path("medium_url").asText(foto.path("url").asText(null));
            if (url != null && url.startsWith("https://")) return url;
        }
        return null;
    }

    /* ------------------------------------------------------------ Wikipédia */

    private String fotoWikipedia(String nome, String idioma) {
        if (nome == null || nome.isBlank()) return null;
        try {
            String titulo = enc(nome.trim().replace(' ', '_')).replace("+", "%20");
            return escolherImagem(get("https://" + idioma + ".wikipedia.org/api/rest_v1/page/summary/" + titulo), nome);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            registrarErro("Wikipédia/" + idioma, nome, e);
            return null;
        }
    }

    /** Miniatura do artigo, ignorando desambiguação, ampliada para 640 px. */
    static String escolherImagem(JsonNode resumo, String nomeEsperado) {
        if (!"standard".equals(resumo.path("type").asText())) return null;
        if (!normalizarNome(resumo.path("title").asText()).equals(normalizarNome(nomeEsperado))) return null;
        String src = resumo.path("thumbnail").path("source").asText(null);
        if (src == null || src.isBlank() || !src.startsWith("https://upload.wikimedia.org/")) return null;
        int larguraOriginal = resumo.path("originalimage").path("width").asInt(0);
        if (larguraOriginal == 0 || larguraOriginal >= 640) src = src.replaceFirst("/\\d+px-", "/640px-");
        return src;
    }

    private static String normalizarNome(String nome) {
        if (nome == null) return "";
        return java.text.Normalizer.normalize(nome, java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .replaceAll("[^\\p{L}\\p{N}]", "")
            .toLowerCase(Locale.ROOT);
    }

    /* ------------------------------------------------------------ utilidades */

    private JsonNode get(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(12))
            .header("Accept", "application/json").header("User-Agent", UA).GET().build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) throw new IllegalStateException("HTTP " + resp.statusCode());
        return json.readTree(resp.body());
    }

    private void registrarErro(String fonte, String nome, Exception e) {
        // 404 = não existe artigo/foto (normal); o resto é falha de rede e vale aparecer no console
        if (e instanceof IllegalStateException && String.valueOf(e.getMessage()).contains("404")) return;
        if (errosDeRede.incrementAndGet() <= 3) {
            log.warn("Não consegui consultar {} para '{}': {}. O navegador vai buscar as fotos sozinho.", fonte, nome, e.toString());
        }
    }

    static String norm(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT).replace('\u00D7', 'x').trim().replaceAll("\\s+", " ");
    }

    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
}
