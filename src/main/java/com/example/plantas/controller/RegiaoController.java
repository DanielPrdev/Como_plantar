package com.example.plantas.controller;

import com.example.plantas.entity.ClimaMensal;
import com.example.plantas.entity.Regiao;
import com.example.plantas.repository.ClimaMensalRepository;
import com.example.plantas.repository.RegiaoRepository;
import com.example.plantas.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/regioes")
public class RegiaoController {
    private final AuthController authController;
    private final UsuarioService usuarioService;
    private final ClimaMensalRepository climaRepository;
    private final RegiaoRepository regiaoRepository;

    public RegiaoController(AuthController authController, UsuarioService usuarioService,
                            ClimaMensalRepository climaRepository, RegiaoRepository regiaoRepository) {
        this.authController = authController;
        this.usuarioService = usuarioService;
        this.climaRepository = climaRepository;
        this.regiaoRepository = regiaoRepository;
    }

    @GetMapping("/ufs")
    public List<String> listarUfs() {
        return regiaoRepository.findDistinctUfs();
    }

    @GetMapping
    public List<Map<String, Object>> listarCidades(@RequestParam String uf) {
        return regiaoRepository.findByUfIgnoreCaseOrderByCidadeAsc(uf).stream()
            .map(regiao -> Map.<String, Object>of(
                "id", regiao.getId(),
                "cidade", regiao.getCidade(),
                "uf", regiao.getUf()
            ))
            .toList();
    }

    @GetMapping("/me")
    public Map<String, Object> minhaRegiao(HttpSession session) {
        Regiao regiao = usuarioService.resolverRegiao(authController.usuarioAtual(session));
        List<ClimaMensal> clima = climaRepository.findByRegiaoIdOrderByMesAsc(regiao.getId());

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("id", regiao.getId());
        resultado.put("cidade", regiao.getCidade());
        resultado.put("uf", regiao.getUf());
        resultado.put("koppen", regiao.getKoppen());
        // Estações calculadas a partir da chuva real da cidade (seca = menos de 60 mm no mês)
        List<Integer> seca = clima.stream().filter(c -> c.getChuvaMm().doubleValue() < 60).map(ClimaMensal::getMes).toList();
        List<Integer> chuvosa = clima.stream().filter(c -> c.getChuvaMm().doubleValue() >= 60).map(ClimaMensal::getMes).toList();
        resultado.put("estacao", Map.of("chuvosa", chuvosa, "seca", seca));
        resultado.put("solo", Map.of(
            "classe", regiao.getSoloClasse(),
            "ph", List.of(regiao.getSoloPhMin(), regiao.getSoloPhMax()),
            "fertilidade", regiao.getSoloFertilidade().name().toLowerCase(),
            "drenagem", regiao.getSoloDrenagem().name().toLowerCase(),
            "textura", regiao.getSoloTextura()
        ));
        resultado.put("clima", clima.stream().map(c -> Map.<String,Object>of(
            "mes", c.getMes(),
            "tmin", c.getTmin(),
            "tmax", c.getTmax(),
            "chuva", c.getChuvaMm(),
            "sol", c.getHorasSol()
        )).toList());
        return resultado;
    }
}
