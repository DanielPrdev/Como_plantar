package com.example.plantas.controller;

import com.example.plantas.service.IbgeLocalidadesService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/localidades")
public class LocalidadeController {
    private final IbgeLocalidadesService localidades;

    public LocalidadeController(IbgeLocalidadesService localidades) {
        this.localidades = localidades;
    }

    @GetMapping("/ufs")
    public List<IbgeLocalidadesService.Estado> estados() {
        return localidades.listarEstados();
    }

    @GetMapping("/municipios")
    public List<IbgeLocalidadesService.Municipio> municipios(@RequestParam String uf) {
        return localidades.listarMunicipios(uf);
    }
}
