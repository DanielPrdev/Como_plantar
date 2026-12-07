package com.example.plantas.controller;

import com.example.plantas.entity.Regiao;
import com.example.plantas.repository.PlantaRepository;
import com.example.plantas.service.RecomendadorService;
import com.example.plantas.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recomendacoes")
public class RecomendacaoController {
    private final AuthController authController;
    private final UsuarioService usuarioService;
    private final PlantaRepository plantas;
    private final RecomendadorService recomendador;

    public RecomendacaoController(AuthController authController, UsuarioService usuarioService,
                                  PlantaRepository plantas, RecomendadorService recomendador) {
        this.authController = authController;
        this.usuarioService = usuarioService;
        this.plantas = plantas;
        this.recomendador = recomendador;
    }

    @GetMapping
    public List<Map<String, Object>> recomendar(@RequestParam(required = false) Integer mes,
                                                @RequestParam(required = false) String ambiente,
                                                HttpSession session) {
        int mesSelecionado = mes == null ? LocalDate.now().getMonthValue() : mes;
        if (mesSelecionado < 1 || mesSelecionado > 12) {
            throw new IllegalArgumentException("O mês deve estar entre 1 e 12");
        }
        if (ambiente != null && !ambiente.isBlank()) ambiente = ambiente.toUpperCase();
        else ambiente = null;
        if (ambiente != null && !List.of("VASO","VARANDA","QUINTAL","JARDIM").contains(ambiente)) {
            throw new IllegalArgumentException("Ambiente inválido");
        }
        Regiao regiao = usuarioService.resolverRegiao(authController.usuarioAtual(session));
        String ambienteFinal = ambiente == null ? "QUINTAL" : ambiente;
        // só plantas que cabem no ambiente (ex.: árvore não vai para vaso); sem dados de ambiente, usa todas
        List<com.example.plantas.entity.Planta> candidatas = plantas.findAtivasPorAmbiente(ambienteFinal);
        if (candidatas.isEmpty()) candidatas = plantas.findByAtivoTrue();
        return recomendador.recomendar(regiao, com.example.plantas.service.PlantaUnicas.deduplicar(candidatas), mesSelecionado, ambienteFinal);
    }
}
