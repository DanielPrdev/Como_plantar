package com.example.plantas.service;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PlantaImagemServiceTest {

    private final ObjectMapper json = new ObjectMapper();

    @Test
    void consideraVariacoesDeTamanhoDaMesmaImagemComoDuplicadas() {
        String pequena = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/pimenta.jpg/330px-pimenta.jpg?source=api";
        String grande = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/pimenta.jpg/640px-pimenta.jpg?source=api";

        assertEquals(PlantaImagemService.chaveImagem(pequena), PlantaImagemService.chaveImagem(grande));
    }

    @Test
    void consideraVariacoesDeTamanhoDoINaturalistComoDuplicadas() {
        String media = "https://inaturalist-open-data.s3.amazonaws.com/photos/123/medium.jpg";
        String grande = "https://inaturalist-open-data.s3.amazonaws.com/photos/123/large.jpg";

        assertEquals(PlantaImagemService.chaveImagem(media), PlantaImagemService.chaveImagem(grande));
    }

    @Test
    void rejeitaImagemDaWikipediaDeUmaPaginaComNomeDiferente() throws Exception {
        String resumo = """
            {
              "type": "standard",
              "title": "Lista de plantas",
              "thumbnail": {
                "source": "https://upload.wikimedia.org/wikipedia/commons/1/1a/planta.jpg",
                "width": 640
              },
              "originalimage": { "width": 1200 }
            }
            """;

        assertNull(PlantaImagemService.escolherImagem(json.readTree(resumo), "Ocimum basilicum"));
    }

    @Test
    void aceitaImagemDaWikipediaQuandoTituloCorrespondeAoNomePesquisado() throws Exception {
        String resumo = """
            {
              "type": "standard",
              "title": "Ocimum_basilicum",
              "thumbnail": {
                "source": "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1a/manjericao.jpg/330px-manjericao.jpg",
                "width": 330
              },
              "originalimage": { "width": 1200 }
            }
            """;

        assertEquals(
            "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1a/manjericao.jpg/640px-manjericao.jpg",
            PlantaImagemService.escolherImagem(json.readTree(resumo), "Ocimum basilicum"));
    }
}
