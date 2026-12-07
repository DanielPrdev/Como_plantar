package com.example.plantas.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Controller
public class PageController {
    @GetMapping(value = {"/", "/index.html"}, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String login() throws IOException {
        return carregarPagina("templates/index.html");
    }

    @GetMapping(value = {"/dashboard", "/dashboard.html"}, produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String dashboard() throws IOException {
        return carregarPagina("templates/dashboard.html");
    }

    private String carregarPagina(String caminho) throws IOException {
        try (var input = new ClassPathResource(caminho).getInputStream()) {
            return StreamUtils.copyToString(input, StandardCharsets.UTF_8);
        }
    }
}
