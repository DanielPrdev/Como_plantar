package com.example.plantas.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "faq_plantas")
public class FaqPlanta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "planta_id") private Long plantaId;
    private String pergunta;
    private String resposta;

    public Long getId() { return id; }
    public Long getPlantaId() { return plantaId; }
    public String getPergunta() { return pergunta; }
    public String getResposta() { return resposta; }
}
