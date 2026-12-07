package com.example.plantas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Conserta textos de plantas gravados com a codificação errada (ex.: "ManjericÃ£o" no lugar de
 * "Manjericão"), que acontece quando o arquivo de dados é lido sem declarar UTF-8. Roda a cada
 * inicialização e só altera o que estiver realmente corrompido.
 */
@Component
public class TextoReparoService implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(TextoReparoService.class);
    private static final List<String> COLUNAS = List.of(
        "nome_comum", "nome_cientifico", "descricao", "rega", "luz_solar", "tipo_solo", "tipo_vaso", "dificuldade");
    // "Ã" ou "Â" seguido de um caractere de controle/símbolo típico de UTF-8 lido como Windows-1252/Latin-1
    private static final Pattern SUSPEITO = Pattern.compile(
        "[\\u00C3\\u00C2][\\u0080-\\u00BF\\u0152\\u0153\\u0160\\u0161\\u0178\\u017D\\u017E\\u0192\\u02C6\\u02DC"
            + "\\u2013\\u2014\\u2018-\\u201E\\u2020-\\u2022\\u2026\\u2030\\u2039\\u203A\\u20AC\\u2122]"
            + "|\\u00E2[\\u0080-\\u00BF\\u20AC\\u201A\\u2018-\\u201E\\u2020-\\u2022\\u2026\\u2030\\u2039\\u203A\\u2122]");

    private final JdbcTemplate jdbc;

    public TextoReparoService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public void run(ApplicationArguments args) {
        try {
            List<Map<String, Object>> linhas = jdbc.queryForList(
                "SELECT id, " + String.join(", ", COLUNAS) + " FROM plantas");
            int corrigidas = 0;
            for (Map<String, Object> linha : linhas) {
                boolean mudou = false;
                for (String col : COLUNAS) {
                    String original = (String) linha.get(col);
                    String reparado = reparar(original);
                    if (reparado != null && !reparado.equals(original)) {
                        jdbc.update("UPDATE plantas SET " + col + " = ? WHERE id = ?", reparado, linha.get("id"));
                        mudou = true;
                    }
                }
                if (mudou) corrigidas++;
            }
            log.info("Textos das plantas verificados: {} plantas, {} corrigidas.", linhas.size(), corrigidas);
        } catch (RuntimeException e) {
            log.warn("Não foi possível verificar a codificação dos textos das plantas: {}", e.toString());
        }
    }

    public static String reparar(String s) {
        if (s == null || !SUSPEITO.matcher(s).find()) return s;
        // desfaz a leitura errada: cada caractere volta ao byte original (Windows-1252 ou Latin-1)
        Charset cp1252 = Charset.forName("windows-1252");
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x100) { bytes.write(c); continue; }          // inclui controles C1 (0x80–0x9F)
            byte[] b = String.valueOf(c).getBytes(cp1252);        // €, ’, “, ™ ... voltam ao byte 0x80–0x9F
            if (b.length != 1 || b[0] == '?') return s;           // caractere legítimo (ex.: "×"): não mexe
            bytes.write(b[0] & 0xFF);
        }
        String r = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        return r.indexOf('\uFFFD') >= 0 ? s : r;
    }
}
