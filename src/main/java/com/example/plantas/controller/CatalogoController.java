package com.example.plantas.controller;

import com.example.plantas.entity.Planta;
import com.example.plantas.repository.PlantaRepository;
import com.example.plantas.service.RecomendadorService;
import com.example.plantas.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CatalogoController {
    private final PlantaRepository plantas;
    private final AuthController auth;
    private final UsuarioService usuarioService;
    private final RecomendadorService recomendador;

    public CatalogoController(PlantaRepository plantas, AuthController auth,
                              UsuarioService usuarioService, RecomendadorService recomendador) {
        this.plantas = plantas;
        this.auth = auth;
        this.usuarioService = usuarioService;
        this.recomendador = recomendador;
    }

    @GetMapping("/plantas")
    public List<Map<String, Object>> listar() {
        return com.example.plantas.service.PlantaUnicas.deduplicar(plantas.findByAtivoTrue()).stream().map(this::json).toList();
    }

    @GetMapping("/plantas/{id}")
    public Map<String, Object> obter(@PathVariable Long id) {
        return json(plantas.findById(id).orElseThrow());
    }

    @GetMapping("/plantas/calendario")
    public List<Map<String, Object>> calendario(@RequestParam(required = false) Integer mes,
                                                HttpSession session) {
        int mesSelecionado = mes == null ? java.time.LocalDate.now().getMonthValue() : mes;
        if (mesSelecionado < 1 || mesSelecionado > 12) {
            throw new IllegalArgumentException("O mês deve estar entre 1 e 12");
        }
        var regiao = usuarioService.resolverRegiao(auth.usuarioAtual(session));
        return recomendador.recomendar(regiao, com.example.plantas.service.PlantaUnicas.deduplicar(plantas.findByAtivoTrue()),
            mesSelecionado, "QUINTAL");
    }

    private Map<String, Object> json(Planta planta) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("id", planta.getId());
        json.put("nome_comum", planta.getNomeComum());
        json.put("nome_cientifico", planta.getNomeCientifico());
        json.put("descricao", planta.getDescricao());
        json.put("rega", planta.getRega());
        json.put("luz_solar", planta.getLuzSolar());
        json.put("tipo_solo", planta.getTipoSolo());
        json.put("tipo_vaso", planta.getTipoVaso());
        json.put("dificuldade", planta.getDificuldade());
        json.put("imagem_url", planta.getImagemUrl());
        json.put("comestivel", planta.getComestivel());
        json.put("toxica", planta.getToxica());
        json.put("ambientes", List.of("VASO","VARANDA","QUINTAL","JARDIM"));
        Map<String, Object> requisitos = new LinkedHashMap<>();
        requisitos.put("temp", java.util.Arrays.asList(planta.getTempMinIdeal(), planta.getTempMaxIdeal()));
        requisitos.put("agua", planta.getNecessidadeAgua() == null ? "media" :
            planta.getNecessidadeAgua().name().toLowerCase());
        requisitos.put("sol", planta.getNecessidadeSol() == null ? "pleno" :
            planta.getNecessidadeSol().name().toLowerCase().replace("meia_sombra", "meia"));
        requisitos.put("ph", java.util.Arrays.asList(planta.getPhMin(), planta.getPhMax()));
        requisitos.put("drenagem", planta.getDrenagem() == null ? "boa" :
            planta.getDrenagem().name().toLowerCase());
        requisitos.put("fertilidade", planta.getFertilidadeExigida() == null ? "media" :
            planta.getFertilidadeExigida().name().toLowerCase());
        json.put("req", requisitos);
        return json;
    }
}
