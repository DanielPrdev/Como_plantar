package com.example.plantas.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.datasource.DataSourceUtils;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;

@Component
public class InitialDataSeeder implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final DataSource dataSource;

    public InitialDataSeeder(JdbcTemplate jdbc, DataSource dataSource) {
        this.jdbc = jdbc;
        this.dataSource = dataSource;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws SQLException {
        Long regiaoInicialId = inserirRegiaoInicialSeNecessario();
        if (regiaoInicialId != null) inserirClimaInicialSeNecessario(regiaoInicialId);

        Long totalPlantas = jdbc.queryForObject("SELECT COUNT(*) FROM plantas", Long.class);
        if (totalPlantas != null && totalPlantas == 0) {
            ScriptUtils.executeSqlScript(
                DataSourceUtils.getConnection(dataSource),
                new EncodedResource(new ClassPathResource("seed/plantas.sql"), StandardCharsets.UTF_8));
            preencherRequisitosDasPlantas();
        }
        ScriptUtils.executeSqlScript(
            DataSourceUtils.getConnection(dataSource),
            new EncodedResource(new ClassPathResource("seed/plantas_adicionais.sql"), StandardCharsets.UTF_8));
        preencherAmbientes();
    }

    private Long inserirRegiaoInicialSeNecessario() {
        Long totalRegioes = jdbc.queryForObject("SELECT COUNT(*) FROM regioes", Long.class);
        if (totalRegioes == null || totalRegioes == 0) {
            jdbc.update("""
                INSERT INTO regioes (
                  cidade, uf, codigo_ibge, latitude, longitude, bioma, koppen,
                  solo_classe, solo_ph_min, solo_ph_max, solo_fertilidade,
                  solo_drenagem, solo_textura, fonte
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                "Águas Lindas de Goiás", "GO", "5200258", -15.761, -48.281,
                "Cerrado", "Aw", "Latossolo (típico do Cerrado)", 4.0, 5.5,
                "BAIXA", "BOA", "argilosa a média",
                "Normais climatológicas conforme referência do projeto; horas de sol estimadas; validar com INMET e Embrapa/IBGE");
        }

        return jdbc.query("""
            SELECT id FROM regioes
            WHERE codigo_ibge = ? OR (cidade = ? AND uf = ?)
            ORDER BY id LIMIT 1
            """, rs -> rs.next() ? rs.getLong(1) : null,
            "5200258", "Águas Lindas de Goiás", "GO");
    }

    private void inserirClimaInicialSeNecessario(long regiaoId) {
        Long totalMeses = jdbc.queryForObject(
            "SELECT COUNT(*) FROM regioes_clima_mensal WHERE regiao_id = ?", Long.class, regiaoId);
        if (totalMeses != null && totalMeses > 0) return;

        Object[][] dados = {
            {1, 19.0, 26.0, 233.0, 5.5}, {2, 18.0, 27.0, 210.0, 6.0},
            {3, 18.0, 27.0, 212.0, 6.0}, {4, 18.0, 27.0, 96.0, 7.5},
            {5, 17.0, 26.0, 19.0, 8.5}, {6, 15.0, 26.0, 5.0, 9.0},
            {7, 15.0, 26.0, 1.0, 9.3}, {8, 16.0, 28.0, 6.0, 9.0},
            {9, 19.0, 30.0, 31.0, 7.5}, {10, 19.0, 29.0, 117.0, 6.3},
            {11, 19.0, 27.0, 223.0, 5.2}, {12, 19.0, 26.0, 255.0, 5.0}
        };
        for (Object[] mes : dados) {
            jdbc.update("""
                INSERT INTO regioes_clima_mensal
                  (regiao_id, mes, tmin, tmax, chuva_mm, horas_sol)
                VALUES (?, ?, ?, ?, ?, ?)
                """, regiaoId, mes[0], mes[1], mes[2], mes[3], mes[4]);
        }
    }

    private void preencherRequisitosDasPlantas() {
        jdbc.update("""
            UPDATE plantas SET temp_min_ideal=18.0, temp_max_ideal=30.0,
              necessidade_agua='MEDIA', necessidade_sol='PLENO',
              ph_min=5.5, ph_max=6.5, drenagem='BOA', fertilidade_exigida='MEDIA'
            """);

        atualizarPlantas("temp_min_ideal=15.0, temp_max_ideal=24.0",
            "Alface", "Rúcula", "Espinafre", "Salsinha", "Camomila",
            "Erva-doce", "Manjerona", "Mandioquinha-salsa");
        atualizarPlantas("temp_min_ideal=20.0, temp_max_ideal=35.0",
            "Pimentão", "Tomate Cereja", "Pepino", "Abobrinha", "Berinjela",
            "Quiabo", "Jiló", "Maxixe", "Coentro", "Capuchinha", "Bertalha",
            "Caruru", "Jambu", "Beldroega", "Taioba", "Inhame");
        atualizarPlantas("necessidade_agua='BAIXA', drenagem='BOA', fertilidade_exigida='BAIXA'",
            "Alecrim", "Lavanda", "Tomilho", "Sálvia", "Orégano", "Capim-limão",
            "Suculenta Echeveria", "Zamioculca", "Espada-de-São-Jorge", "Arruda",
            "Alecrim-pimenta", "Citronela", "Beldroega", "Batata-doce");
        atualizarPlantas("necessidade_agua='ALTA', drenagem='UMIDA', fertilidade_exigida='ALTA'",
            "Hortelã", "Samambaia", "Agrião", "Hortelã-pimenta", "Espinafre",
            "Couve", "Couve-manteiga", "Taioba", "Jambu", "Azedinha", "Araruta",
            "Inhame", "Singônio");
        atualizarPlantas("necessidade_sol='MEIA_SOMBRA'",
            "Hortelã", "Samambaia", "Zamioculca", "Jiboia", "Espada-de-São-Jorge",
            "Agrião", "Rúcula", "Erva-cidreira (Melissa)", "Boldo", "Hortelã-pimenta",
            "Espinafre", "Chuchu", "Mandioquinha-salsa", "Taioba", "Azedinha",
            "Jambu", "Araruta", "Bromélia", "Íris-da-praia", "Singônio");
        atualizarPlantas("necessidade_sol='DIFUSA'",
            "Samambaia", "Zamioculca", "Espada-de-São-Jorge", "Jiboia", "Singônio");
        atualizarPlantas("ph_min=5.8, ph_max=6.8",
            "Salsinha", "Alface", "Tomate Cereja", "Couve", "Couve-manteiga",
            "Coentro", "Hortelã");
        atualizarPlantas("ph_min=6.0, ph_max=7.5",
            "Alecrim", "Lavanda", "Tomilho", "Sálvia", "Orégano");
        atualizarPlantas("fertilidade_exigida='ALTA'",
            "Tomate Cereja", "Pimentão", "Pepino", "Abobrinha", "Berinjela",
            "Couve", "Couve-manteiga", "Hortelã", "Agrião", "Samambaia");
    }

    private void atualizarPlantas(String campos, String... nomes) {
        String placeholders = String.join(",", Collections.nCopies(nomes.length, "?"));
        Object[] parametros = Arrays.copyOf(nomes, nomes.length, Object[].class);
        jdbc.update("UPDATE plantas SET " + campos + " WHERE nome_comum IN (" + placeholders + ")", parametros);
    }

    private void preencherAmbientes() {
        jdbc.update("""
            DELETE FROM plantas_ambientes
            WHERE ambiente IN ('VASO', 'VARANDA')
              AND planta_id IN (
                SELECT id FROM plantas WHERE tipo_vaso LIKE '%Grande%'
              )
            """);
        jdbc.update("""
            INSERT IGNORE INTO plantas_ambientes (planta_id, ambiente)
            SELECT id, 'VASO' FROM plantas
            WHERE tipo_vaso NOT LIKE '%Grande%'
              AND nome_comum NOT IN ('Sibipiruna','Coração-de-negro')
            """);
        jdbc.update("""
            INSERT IGNORE INTO plantas_ambientes (planta_id, ambiente)
            SELECT id, 'VARANDA' FROM plantas
            WHERE tipo_vaso NOT LIKE '%Grande%'
              AND nome_comum NOT IN ('Sibipiruna','Coração-de-negro')
            """);
        jdbc.update("""
            INSERT IGNORE INTO plantas_ambientes (planta_id, ambiente)
            SELECT id, 'QUINTAL' FROM plantas
            WHERE nome_comum NOT IN ('Zamioculca','Samambaia','Jiboia','Singônio','Suculenta Echeveria')
            """);
        jdbc.update("""
            INSERT IGNORE INTO plantas_ambientes (planta_id, ambiente)
            SELECT id, 'JARDIM' FROM plantas
            WHERE nome_comum NOT IN ('Zamioculca','Samambaia','Jiboia','Singônio','Suculenta Echeveria')
            """);
    }
}
