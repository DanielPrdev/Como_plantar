package com.example.plantas.service;

import com.example.plantas.entity.ClimaMensal;
import com.example.plantas.entity.Planta;
import com.example.plantas.entity.Regiao;
import com.example.plantas.entity.Planta.*;
import com.example.plantas.repository.ClimaMensalRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class RecomendadorService {
    private final ClimaMensalRepository climaRepository;
    private final Map<String, List<Map<String, Object>>> cache = new java.util.concurrent.ConcurrentHashMap<>();
    private final double pesoClima;
    private final double pesoAgua;
    private final double pesoSol;
    private final double pesoSolo;
    private final int limiteOtima;
    private final int limiteBoa;
    private final int limiteCuidados;

    public RecomendadorService(ClimaMensalRepository climaRepository,
                               @Value("${recomendacao.peso-clima:0.35}") double pesoClima,
                               @Value("${recomendacao.peso-agua:0.20}") double pesoAgua,
                               @Value("${recomendacao.peso-sol:0.20}") double pesoSol,
                               @Value("${recomendacao.peso-solo:0.25}") double pesoSolo,
                               @Value("${recomendacao.limite-otima:75}") int limiteOtima,
                               @Value("${recomendacao.limite-boa:55}") int limiteBoa,
                               @Value("${recomendacao.limite-cuidados:40}") int limiteCuidados) {
        this.climaRepository = climaRepository;
        this.pesoClima = pesoClima;
        this.pesoAgua = pesoAgua;
        this.pesoSol = pesoSol;
        this.pesoSolo = pesoSolo;
        this.limiteOtima = limiteOtima;
        this.limiteBoa = limiteBoa;
        this.limiteCuidados = limiteCuidados;
    }

    public void limparCache() {
        cache.clear();
    }

    public void limparCacheDaRegiao(Long regiaoId) {
        cache.keySet().removeIf(key -> key.startsWith(regiaoId + ":"));
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private double faixa(double value, double min, double max, double tolerance) {
        if (value >= min && value <= max) return 1.0;
        double distancia = value < min ? min - value : value - max;
        return clamp(1.0 - distancia / tolerance, 0.0, 1.0);
    }

    public List<Map<String, Object>> recomendar(Regiao regiao, List<Planta> plantas,
                                                 int mes, String ambiente) {
        String ambNormalizado = ambiente == null ? "QUINTAL" : ambiente.toUpperCase();
        String chave = regiao.getId() + ":" + mes + ":" + ambNormalizado;
        List<Map<String, Object>> cacheExistente = cache.get(chave);
        if (cacheExistente != null) return cacheExistente;

        Optional<ClimaMensal> climaOpt = climaRepository.findByRegiaoIdOrderByMesAsc(regiao.getId())
            .stream().filter(c -> c.getMes() == mes).findFirst();
        if (climaOpt.isEmpty()) throw new IllegalArgumentException("Não há clima cadastrado para este mês");

        ClimaMensal clima = climaOpt.get();
        String amb = ambNormalizado;
        boolean soloControlado = amb.equals("VASO") || amb.equals("VARANDA");
        boolean irrigacaoManual = amb.equals("VASO") || amb.equals("VARANDA");
        double fatorSol = amb.equals("VASO") ? 0.85 : amb.equals("VARANDA") ? 0.70 : 1.0;

        List<Map<String, Object>> resultado = new ArrayList<>();
        double tmin = clima.getTmin().doubleValue();
        double tmax = clima.getTmax().doubleValue();
        double temperaturaMedia = (tmin + tmax) / 2.0;
        double chuva = clima.getChuvaMm().doubleValue();

        for (Planta planta : plantas) {
            if (!Boolean.TRUE.equals(planta.getAtivo())) continue;
            if (planta.getTempMinIdeal() == null || planta.getTempMaxIdeal() == null ||
                planta.getNecessidadeAgua() == null || planta.getNecessidadeSol() == null ||
                planta.getPhMin() == null || planta.getPhMax() == null) continue;

            List<String> motivos = new ArrayList<>();
            List<String> alertas = new ArrayList<>();
            List<String> correcoes = new ArrayList<>();

            double climaScore = faixa(
                temperaturaMedia,
                planta.getTempMinIdeal().doubleValue(),
                planta.getTempMaxIdeal().doubleValue(),
                8.0
            );
            if (climaScore >= 0.8) {
                motivos.add(String.format("Temperatura média de %.1f°C dentro da faixa ideal (%.1f–%.1f°C).",
                    temperaturaMedia, planta.getTempMinIdeal(), planta.getTempMaxIdeal()));
            } else {
                alertas.add(String.format("Temperatura média de %.1f°C fora da faixa ideal (%.1f–%.1f°C).",
                    temperaturaMedia, planta.getTempMinIdeal(), planta.getTempMaxIdeal()));
            }

            double[] faixaAgua = switch (planta.getNecessidadeAgua()) {
                case BAIXA -> new double[]{30, 120};
                case MEDIA -> new double[]{80, 200};
                case ALTA -> new double[]{150, 300};
            };
            double agua = faixa(chuva, faixaAgua[0], faixaAgua[1], 60);
            if (irrigacaoManual) agua = Math.max(agua, 0.7);

            boolean seco = chuva < 60 && planta.getNecessidadeAgua() != Agua.BAIXA;
            if (seco) {
                alertas.add(String.format("Mês seco (%.0f mm de chuva): %s",
                    chuva, irrigacaoManual ? "será preciso irrigar com frequência." :
                        "só plante se puder irrigar com regularidade."));
            } else if (agua >= 0.8) {
                motivos.add("A chuva do mês (" + (int) chuva + " mm) atende à necessidade de água.");
            }

            double horas = clima.getHorasSol().doubleValue() * fatorSol;
            double sol;
            if (planta.getNecessidadeSol() == Sol.DIFUSA) {
                sol = horas <= 4
                    ? 1.0
                    : clamp(1.0 - (horas - 4) / 8.0, 0.0, 1.0);
            } else {
                double exigencia = planta.getNecessidadeSol() == Sol.PLENO ? 6.0 : 3.0;
                sol = clamp(horas / exigencia, 0.0, 1.0);
            }

            if (sol >= 0.8) {
                String descricaoSol = planta.getNecessidadeSol() == Sol.PLENO ? "sol pleno" :
                    planta.getNecessidadeSol() == Sol.MEIA_SOMBRA ? "meia-sombra" : "luz difusa";
                motivos.add(String.format("Sol suficiente (~%.1f h/dia) para uma planta de %s.", horas, descricaoSol));
            } else if (planta.getNecessidadeSol() == Sol.DIFUSA) {
                alertas.add("Sol forte nesta época: mantenha a planta à sombra ou em luz filtrada.");
            } else {
                alertas.add(String.format("Pouco sol (~%.1f h/dia) para esta planta%s.",
                    horas, amb.equals("VARANDA") ? ": escolha o ponto mais iluminado" : ""));
            }

            double solo = 1.0;
            if (soloControlado) {
                motivos.add("Em vaso ou varanda você escolhe o substrato, então o solo da região não limita.");
            } else {
                double phSoloMin = regiao.getSoloPhMin().doubleValue();
                double phSoloMax = regiao.getSoloPhMax().doubleValue();
                double gap = Math.max(0,
                    Math.max(planta.getPhMin().doubleValue() - phSoloMax,
                             phSoloMin - planta.getPhMax().doubleValue()));
                solo -= Math.min(0.6, gap * 0.4);
                if (gap > 0) {
                    correcoes.add(String.format(
                        "Calagem para ajustar o pH (solo da região: %.1f–%.1f; a planta prefere %.1f–%.1f).",
                        phSoloMin, phSoloMax,
                        planta.getPhMin(), planta.getPhMax()));
                }
                if (planta.getFertilidadeExigida() == Fertilidade.ALTA &&
                    regiao.getSoloFertilidade() == Regiao.Fertilidade.BAIXA) {
                    solo -= 0.2;
                    correcoes.add("Adubação orgânica: o solo da região tem baixa fertilidade natural.");
                }
                if (planta.getDrenagem() == Drenagem.UMIDA &&
                    regiao.getSoloDrenagem() == Regiao.Drenagem.BOA) {
                    solo -= 0.15;
                    correcoes.add("Cobertura morta e regas mais frequentes: o solo da região drena rápido.");
                }
                solo = clamp(solo, 0.0, 1.0);
                if (solo >= 0.8) motivos.add("O solo da região combina com a planta.");
            }

            int score = (int) Math.round(100 * (
                pesoClima * climaScore + pesoAgua * agua + pesoSol * sol + pesoSolo * solo));

            boolean eliminada = climaScore < 0.3 || sol < 0.3;
            String classe;
            if (eliminada) classe = "NAO_RECOMENDADA";
            else if (score >= limiteOtima) classe = "OTIMA";
            else if (score >= limiteBoa) classe = "BOA";
            else if (score >= limiteCuidados) classe = "COM_CUIDADOS";
            else classe = "NAO_RECOMENDADA";

            if (seco && !irrigacaoManual &&
                (classe.equals("OTIMA") || classe.equals("BOA"))) {
                classe = "COM_CUIDADOS";
            }
            if (classe.equals("NAO_RECOMENDADA")) continue;
            if (motivos.isEmpty()) motivos.add("Esta planta recebeu uma pontuação compatível com as condições do mês.");

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("planta_id", planta.getId());
            item.put("score", score);
            item.put("classe", classe);
            item.put("componentes", Map.of("clima", climaScore, "agua", agua, "sol", sol, "solo", solo));
            item.put("motivos", motivos);
            item.put("alertas", alertas);
            item.put("correcoes", correcoes);
            Map<String, Object> plantaJson = new LinkedHashMap<>();
            plantaJson.put("id", planta.getId());
            plantaJson.put("nome_comum", planta.getNomeComum());
            plantaJson.put("nome_cientifico", planta.getNomeCientifico());
            plantaJson.put("imagem_url", planta.getImagemUrl());
            plantaJson.put("dificuldade", planta.getDificuldade());
            item.put("planta", plantaJson);
            resultado.add(item);
        }

        resultado.sort((a, b) -> Integer.compare((Integer) b.get("score"), (Integer) a.get("score")));
        cache.put(chave, Collections.unmodifiableList(new ArrayList<>(resultado)));
        return resultado;
    }
}
