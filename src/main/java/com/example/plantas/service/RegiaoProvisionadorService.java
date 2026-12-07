package com.example.plantas.service;

import com.example.plantas.entity.Regiao;
import com.example.plantas.repository.RegiaoRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cria a "região" (clima mensal + solo) de QUALQUER município brasileiro na primeira vez
 * que alguém o escolhe, usando fontes públicas e gratuitas:
 *  - coordenadas: Open-Meteo Geocoding
 *  - clima: Open-Meteo Historical (reanálise ERA5), média dos últimos 10 anos fechados
 *  - solo: ISRIC SoilGrids (pH, argila, CTC); se estiver fora do ar, usa um padrão de solo
 *    tropical ácido e registra isso no campo "fonte".
 * O resultado é gravado em regioes / regioes_clima_mensal, então só é buscado uma vez por cidade.
 */
@Service
public class RegiaoProvisionadorService {
    private static final String GEOCODING = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String ARCHIVE = "https://archive-api.open-meteo.com/v1/archive";
    private static final String SOILGRIDS = "https://rest.isric.org/soilgrids/v2.0/properties/query";
    private static final int ANOS_DE_HISTORICO = 10;

    private final RegiaoRepository regioes;
    private final IbgeLocalidadesService ibge;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate tx;
    private final ObjectMapper json;
    private static final Logger log = LoggerFactory.getLogger(RegiaoProvisionadorService.class);
    private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
        .connectTimeout(Duration.ofSeconds(8)).build();
    private final Map<String, Object> travas = new ConcurrentHashMap<>();

    public RegiaoProvisionadorService(RegiaoRepository regioes, IbgeLocalidadesService ibge, JdbcTemplate jdbc,
                                      PlatformTransactionManager txManager, ObjectMapper json) {
        this.regioes = regioes;
        this.ibge = ibge;
        this.jdbc = jdbc;
        this.tx = new TransactionTemplate(txManager);
        this.json = json;
    }

    /* ------------------------------------------------------------------ API pública */

    public Regiao obterOuCriar(String codigoIbge, String cidade, String uf) {
        if (codigoIbge == null || !codigoIbge.matches("\\d{7}") || cidade == null || cidade.isBlank()
            || uf == null || !uf.matches("[A-Za-z]{2}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione uma cidade válida");
        }
        Optional<Regiao> existente = regioes.findByCodigoIbge(codigoIbge);
        if (existente.isPresent()) return existente.get();

        synchronized (travas.computeIfAbsent(codigoIbge, k -> new Object())) {
            existente = regioes.findByCodigoIbge(codigoIbge);
            if (existente.isPresent()) return existente.get();

            String ufMaiuscula = uf.toUpperCase(Locale.ROOT);
            double[] coord = buscarCoordenadas(cidade, ufMaiuscula);
            List<double[]> clima = buscarClima(coord[0], coord[1]);   // 12 linhas: tmin,tmax,chuva,sol
            Solo solo = buscarSolo(coord[0], coord[1]);
            String koppen = classificarKoppen(clima, coord[0]);
            String fonte = "Clima: Open-Meteo/ERA5, média de " + ANOS_DE_HISTORICO
                + " anos (sol = horas de brilho solar); Köppen aproximado a partir desses dados; solo: " + solo.fonte
                + ". Dados estimados por satélite/reanálise: confirmar com INMET e análise de solo local.";

            try {
                tx.executeWithoutResult(status -> {
                    jdbc.update("""
                        INSERT INTO regioes (cidade, uf, codigo_ibge, latitude, longitude, bioma, koppen,
                          solo_classe, solo_ph_min, solo_ph_max, solo_fertilidade, solo_drenagem, solo_textura, fonte)
                        VALUES (?, ?, ?, ?, ?, NULL, ?, ?, ?, ?, ?, ?, ?, ?)
                        """, cidade.trim(), ufMaiuscula, codigoIbge, coord[0], coord[1], koppen,
                        solo.classe, solo.phMin, solo.phMax, solo.fertilidade, solo.drenagem, solo.textura, fonte);
                    Long id = jdbc.queryForObject("SELECT id FROM regioes WHERE codigo_ibge = ?", Long.class, codigoIbge);
                    for (int m = 1; m <= 12; m++) {
                        double[] c = clima.get(m - 1);
                        jdbc.update("""
                            INSERT INTO regioes_clima_mensal (regiao_id, mes, tmin, tmax, chuva_mm, horas_sol)
                            VALUES (?, ?, ?, ?, ?, ?)
                            """, id, m, c[0], c[1], c[2], c[3]);
                    }
                });
            } catch (DuplicateKeyException ignored) {
                // outra requisição criou a mesma cidade ao mesmo tempo: basta ler a existente
            }
            return regioes.findByCodigoIbge(codigoIbge).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível salvar a região"));
        }
    }

    /* ------------------------------------------------------------------ coordenadas */

    private double[] buscarCoordenadas(String cidade, String uf) {
        String nomeEstado = ibge.listarEstados().stream()
            .filter(e -> e.sigla().equalsIgnoreCase(uf)).map(IbgeLocalidadesService.Estado::nome)
            .findFirst().orElse(uf);
        for (String consulta : List.of(cidade, semAcento(cidade))) {
            JsonNode dados = get(GEOCODING + "?name=" + enc(consulta) + "&count=30&language=pt&format=json&countryCode=BR",
                Duration.ofSeconds(15), 2);
            JsonNode lista = dados.path("results");
            if (!lista.isArray()) continue;
            JsonNode melhor = null;
            for (JsonNode r : lista) {
                if (semAcento(r.path("admin1").asText("")).equalsIgnoreCase(semAcento(nomeEstado))) {
                    if (melhor == null || r.path("population").asLong(0) > melhor.path("population").asLong(0)) melhor = r;
                }
            }
            if (melhor != null && melhor.hasNonNull("latitude")) {
                return new double[]{melhor.path("latitude").asDouble(), melhor.path("longitude").asDouble()};
            }
        }
        throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
            "Não encontramos as coordenadas de " + cidade + "/" + uf + " para buscar clima e solo.");
    }

    /* ------------------------------------------------------------------ clima */

    private List<double[]> buscarClima(double lat, double lon) {
        int fim = LocalDate.now().getYear() - 1;
        int inicio = fim - ANOS_DE_HISTORICO + 1;
        String url = ARCHIVE + "?latitude=" + lat + "&longitude=" + lon
            + "&start_date=" + inicio + "-01-01&end_date=" + fim + "-12-31"
            + "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum,sunshine_duration"
            + "&timezone=" + enc("America/Sao_Paulo");
        JsonNode dados = get(url, Duration.ofSeconds(60), 2);
        List<double[]> resultado = agregarClimaMensal(dados.path("daily"));
        if (resultado == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                "O serviço de clima não devolveu dados para esta cidade. Tente novamente em instantes.");
        }
        return resultado;
    }

    /** Transforma as séries diárias em 12 médias mensais: {tmin, tmax, chuva_mm_no_mes, horas_sol_por_dia}. */
    static List<double[]> agregarClimaMensal(JsonNode daily) {
        JsonNode datas = daily.path("time"), tmax = daily.path("temperature_2m_max"),
            tmin = daily.path("temperature_2m_min"), chuva = daily.path("precipitation_sum"),
            sol = daily.path("sunshine_duration");
        if (!datas.isArray() || datas.size() == 0) return null;

        double[] somaTmin = new double[12], somaTmax = new double[12], somaSol = new double[12];
        int[] nTmin = new int[12], nTmax = new int[12], nSol = new int[12];
        Map<String, Double> chuvaPorAnoMes = new HashMap<>();
        for (int i = 0; i < datas.size(); i++) {
            String d = datas.get(i).asText();               // AAAA-MM-DD
            int m = Integer.parseInt(d.substring(5, 7)) - 1;
            if (tmin.path(i).isNumber()) { somaTmin[m] += tmin.get(i).asDouble(); nTmin[m]++; }
            if (tmax.path(i).isNumber()) { somaTmax[m] += tmax.get(i).asDouble(); nTmax[m]++; }
            if (sol.path(i).isNumber()) { somaSol[m] += sol.get(i).asDouble() / 3600.0; nSol[m]++; }
            if (chuva.path(i).isNumber()) chuvaPorAnoMes.merge(d.substring(0, 7), chuva.get(i).asDouble(), Double::sum);
        }
        double[] somaChuva = new double[12];
        int[] anos = new int[12];
        for (Map.Entry<String, Double> e : chuvaPorAnoMes.entrySet()) {
            int m = Integer.parseInt(e.getKey().substring(5, 7)) - 1;
            somaChuva[m] += e.getValue();
            anos[m]++;
        }
        List<double[]> out = new ArrayList<>();
        for (int m = 0; m < 12; m++) {
            if (nTmin[m] == 0 || nTmax[m] == 0 || anos[m] == 0) return null;
            double horasSol = nSol[m] > 0 ? somaSol[m] / nSol[m] : 6.5;   // sem dado de sol: valor médio razoável
            out.add(new double[]{
                arred(somaTmin[m] / nTmin[m]), arred(somaTmax[m] / nTmax[m]),
                arred(somaChuva[m] / anos[m]), arred(Math.min(14.0, horasSol))});
        }
        return out;
    }

    /** Köppen aproximado (suficiente para exibir e para as estações seca/chuvosa). */
    static String classificarKoppen(List<double[]> clima, double lat) {
        double[] tm = new double[12], p = new double[12];
        for (int m = 0; m < 12; m++) { tm[m] = (clima.get(m)[0] + clima.get(m)[1]) / 2.0; p[m] = clima.get(m)[2]; }
        double tAnual = Arrays.stream(tm).average().orElse(20), pAnual = Arrays.stream(p).sum();
        double tFrio = Arrays.stream(tm).min().orElse(20), tQuente = Arrays.stream(tm).max().orElse(25);
        double pSeco = Arrays.stream(p).min().orElse(0);

        // verão = out–mar no hemisfério sul; inverno = abr–set
        int[] verao = lat < 0 ? new int[]{9, 10, 11, 0, 1, 2} : new int[]{3, 4, 5, 6, 7, 8};
        double pVerao = 0, pInverno = 0, secoVerao = Double.MAX_VALUE, secoInverno = Double.MAX_VALUE,
            umidoVerao = 0, umidoInverno = 0;
        Set<Integer> setVerao = new HashSet<>();
        for (int m : verao) setVerao.add(m);
        for (int m = 0; m < 12; m++) {
            if (setVerao.contains(m)) { pVerao += p[m]; secoVerao = Math.min(secoVerao, p[m]); umidoVerao = Math.max(umidoVerao, p[m]); }
            else { pInverno += p[m]; secoInverno = Math.min(secoInverno, p[m]); umidoInverno = Math.max(umidoInverno, p[m]); }
        }

        if (tFrio >= 18) {
            if (pSeco >= 60) return "Af";
            if (pSeco >= 100 - pAnual / 25.0) return "Am";
            return pInverno < pVerao ? "Aw" : "As";
        }
        double limiar = pVerao >= 0.7 * pAnual ? 20 * tAnual + 280 : pInverno >= 0.7 * pAnual ? 20 * tAnual : 20 * tAnual + 140;
        if (pAnual < limiar) return (pAnual < limiar / 2 ? "BW" : "BS") + (tAnual >= 18 ? "h" : "k");
        String segunda = (secoInverno < 40 && secoInverno < umidoVerao / 10.0) ? "w"
            : (secoVerao < 40 && secoVerao < umidoInverno / 3.0) ? "s" : "f";
        return "C" + segunda + (tQuente >= 22 ? "a" : "b");
    }

    /* ------------------------------------------------------------------ solo */

    private record Solo(String classe, double phMin, double phMax, String fertilidade, String drenagem,
                        String textura, String fonte) {}

    private Solo buscarSolo(double lat, double lon) {
        try {
            String url = SOILGRIDS + "?lon=" + lon + "&lat=" + lat
                + "&property=phh2o&property=clay&property=cec&depth=0-5cm&depth=5-15cm&value=mean";
            Solo solo = interpretarSolo(get(url, Duration.ofSeconds(15), 1));
            if (solo != null) return solo;
        } catch (RuntimeException ignored) {
            // SoilGrids é instável: cai no padrão abaixo em vez de impedir o cadastro da cidade
        }
        return new Solo("Solo tropical típico (estimativa padrão)", 4.6, 5.6, "BAIXA", "BOA", "não informada",
            "estimativa padrão para solos tropicais brasileiros (ácidos e de baixa fertilidade), pois o SoilGrids não respondeu");
    }

    static Solo interpretarSolo(JsonNode resposta) {
        Double ph = null, argila = null, ctc = null;
        for (JsonNode camada : resposta.path("properties").path("layers")) {
            double fator = camada.path("unit_measure").path("d_factor").asDouble(1.0);
            if (fator == 0) fator = 1.0;
            double soma = 0; int n = 0;
            for (JsonNode prof : camada.path("depths")) {
                JsonNode v = prof.path("values").path("mean");
                if (v.isNumber()) { soma += v.asDouble() / fator; n++; }
            }
            if (n == 0) continue;
            double media = soma / n;
            switch (camada.path("name").asText()) {
                case "phh2o" -> ph = media;
                case "clay" -> argila = media;      // %
                case "cec" -> ctc = media;          // cmolc/kg
                default -> { }
            }
        }
        if (ph == null) return null;
        double phCentro = Math.max(3.8, Math.min(8.0, ph));
        String fertilidade = ctc == null ? "BAIXA" : ctc < 8 ? "BAIXA" : ctc < 15 ? "MEDIA" : "ALTA";
        String textura = argila == null ? "não informada" : argila < 15 ? "arenosa" : argila < 35 ? "média" : "argilosa";
        String drenagem = argila != null && argila >= 55 ? "UMIDA" : "BOA";
        return new Solo("Solo estimado pelo SoilGrids (textura " + textura + ")",
            arred(Math.max(3.5, phCentro - 0.5)), arred(Math.min(8.5, phCentro + 0.5)),
            fertilidade, drenagem, textura, "ISRIC SoilGrids (0–15 cm)");
    }

    /* ------------------------------------------------------------------ utilidades */

    private JsonNode get(String url, Duration timeout, int tentativas) {
        RuntimeException ultimo = null;
        for (int t = 0; t <= tentativas; t++) {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(timeout)
                    .header("Accept", "application/json").GET().build();
                HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) return json.readTree(resp.body());
                ultimo = new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Um serviço de dados climáticos/solo respondeu com erro " + resp.statusCode() + ". Tente novamente em instantes.");
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "A consulta foi interrompida.", ex);
            } catch (Exception ex) {
                log.warn("Falha ao consultar {}: {}", url, ex.toString());
                ultimo = new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Não foi possível consultar os dados de clima e solo agora. Verifique a internet e tente novamente.", ex);
            }
            try { Thread.sleep(1200L * (t + 1)); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); break; }
        }
        throw ultimo != null ? ultimo : new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Falha ao consultar dados externos.");
    }

    private static double arred(double v) { return Math.round(v * 10.0) / 10.0; }
    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
    private static String semAcento(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
