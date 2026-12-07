package com.example.plantas.controller;

import com.example.plantas.entity.*;
import com.example.plantas.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class OperacaoController {
    private final AuthController auth;
    private final PlantioRepository plantios;
    private final UsuarioRepository usuarios;
    private final FaqPlantaRepository faqs;

    public OperacaoController(AuthController auth, PlantioRepository plantios,
                              UsuarioRepository usuarios,
                              FaqPlantaRepository faqs) {
        this.auth = auth;
        this.plantios = plantios;
        this.usuarios = usuarios;
        this.faqs = faqs;
    }

    @GetMapping("/plantios")
    public List<Map<String, Object>> listarPlantios(HttpSession session) {
        Usuario usuario = auth.usuarioAtual(session);
        return plantios.findByUsuarioId(usuario.getId()).stream().map(this::plantioJson).toList();
    }

    public record PlantioBody(Long planta_id, String local, LocalDate data_plantio,
                              Integer quantidade, String observacoes) {}

    @PostMapping("/plantios")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> criarPlantio(@RequestBody PlantioBody body, HttpSession session) {
        Usuario usuario = auth.usuarioAtual(session);
        if (body.quantidade() == null || body.quantidade() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantidade inválida");
        }
        Plantio plantio = new Plantio();
        plantio.setUsuarioId(usuario.getId());
        plantio.setPlantaId(body.planta_id());
        plantio.setLocal(Plantio.Ambiente.valueOf(body.local()));
        plantio.setDataPlantio(body.data_plantio());
        plantio.setQuantidade(body.quantidade());
        plantio.setObservacoes(body.observacoes());
        return plantioJson(plantios.save(plantio));
    }

    @PutMapping("/plantios/{id}")
    public Map<String, Object> atualizarPlantio(@PathVariable Long id, @RequestBody PlantioBody body,
                                    HttpSession session) {
        Usuario usuario = auth.usuarioAtual(session);
        Plantio plantio = plantios.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plantio não encontrado"));
        if (!plantio.getUsuarioId().equals(usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Plantio não pertence ao usuário");
        }
        if (body.planta_id() != null) plantio.setPlantaId(body.planta_id());
        if (body.local() != null) plantio.setLocal(Plantio.Ambiente.valueOf(body.local()));
        if (body.data_plantio() != null) plantio.setDataPlantio(body.data_plantio());
        if (body.quantidade() != null) plantio.setQuantidade(body.quantidade());
        if (body.observacoes() != null) plantio.setObservacoes(body.observacoes());
        return plantioJson(plantios.save(plantio));
    }

    @DeleteMapping("/plantios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirPlantio(@PathVariable Long id, HttpSession session) {
        Usuario usuario = auth.usuarioAtual(session);
        Plantio plantio = plantios.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plantio não encontrado"));
        if (!plantio.getUsuarioId().equals(usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Plantio não pertence ao usuário");
        }
        plantios.delete(plantio);
    }

    @GetMapping("/plantas/{id}/faq")
    public List<FaqPlanta> faq(@PathVariable Long id) {
        return faqs.findByPlantaId(id);
    }

    private Map<String, Object> plantioJson(Plantio plantio) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", plantio.getId());
        item.put("usuario_id", plantio.getUsuarioId());
        item.put("planta_id", plantio.getPlantaId());
        item.put("local", plantio.getLocal());
        item.put("data_plantio", plantio.getDataPlantio());
        item.put("quantidade", plantio.getQuantidade());
        item.put("observacoes", plantio.getObservacoes());
        return item;
    }

}
