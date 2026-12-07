package com.example.plantas.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class IbgeLocalidadesService {
    private static final String API = "https://servicodados.ibge.gov.br/api/v1/localidades";

    private static final Logger log = LoggerFactory.getLogger(IbgeLocalidadesService.class);
    private final HttpClient http = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .connectTimeout(Duration.ofSeconds(5))
        .build();
    // listas do IBGE quase nunca mudam: guarda em memória depois da primeira consulta bem-sucedida
    private volatile List<Estado> cacheEstados;
    private final Map<String, List<Municipio>> cacheMunicipios = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public IbgeLocalidadesService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public record Estado(long id, String sigla, String nome) {}
    public record Municipio(long codigo_ibge, String nome) {}

    public List<Estado> listarEstados() {
        if (cacheEstados != null) return cacheEstados;
        JsonNode dados = requisitar(API + "/estados?orderBy=nome");
        List<Estado> estados = new ArrayList<>();
        for (JsonNode estado : dados) {
            estados.add(new Estado(
                estado.path("id").asLong(),
                estado.path("sigla").asText(),
                estado.path("nome").asText()
            ));
        }
        cacheEstados = estados;
        return estados;
    }

    public List<Municipio> listarMunicipios(String uf) {
        if (uf == null || !uf.matches("[A-Za-z]{2}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe uma UF válida");
        }

        List<Municipio> emCache = cacheMunicipios.get(uf.toUpperCase());
        if (emCache != null) return emCache;
        JsonNode dados = requisitar(API + "/estados/" + uf.toUpperCase() + "/municipios?orderBy=nome");
        List<Municipio> municipios = new ArrayList<>();
        for (JsonNode municipio : dados) {
            municipios.add(new Municipio(
                municipio.path("id").asLong(),
                municipio.path("nome").asText()
            ));
        }
        cacheMunicipios.put(uf.toUpperCase(), municipios);
        return municipios;
    }

    private JsonNode requisitar(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(10))
            .header("Accept", "application/json")
            .GET()
            .build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "O serviço de localidades do IBGE está indisponível. Tente novamente.");
            }
            return objectMapper.readTree(response.body());
        } catch (IOException ex) {
            log.warn("Falha ao consultar o IBGE em {}: {}", url, ex.toString());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                "Não foi possível consultar as localidades do IBGE. Tente novamente.", ex);
        } catch (RuntimeException ex) {
            if (ex instanceof ResponseStatusException) throw ex;
            log.warn("Resposta inesperada do IBGE em {}: {}", url, ex.toString());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                "O IBGE devolveu uma resposta inesperada. Tente novamente.", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "A consulta de localidades foi interrompida. Tente novamente.", ex);
        }
    }
}
