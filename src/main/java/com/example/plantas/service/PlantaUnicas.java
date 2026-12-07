package com.example.plantas.service;

import com.example.plantas.entity.Planta;

import java.text.Normalizer;
import java.util.*;

/** Garante uma planta por nome na tela, mesmo que o banco tenha linhas repetidas (ex.: dados carregados duas vezes). */
public final class PlantaUnicas {
    private PlantaUnicas() {}

    public static List<Planta> deduplicar(List<Planta> plantas) {
        List<Planta> ordenadas = new ArrayList<>(plantas);
        ordenadas.sort(Comparator.comparing(Planta::getId, Comparator.nullsLast(Comparator.naturalOrder())));
        Map<String, Planta> porNome = new LinkedHashMap<>();
        for (Planta p : ordenadas) porNome.putIfAbsent(chave(p.getNomeComum()), p);   // fica a de menor id
        return new ArrayList<>(porNome.values());
    }

    static String chave(String nome) {
        if (nome == null) return "";
        return Normalizer.normalize(nome, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
