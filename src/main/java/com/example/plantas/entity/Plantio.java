package com.example.plantas.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "plantios")
public class Plantio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "usuario_id") private Long usuarioId;
    @Column(name = "planta_id") private Long plantaId;
    @Enumerated(EnumType.STRING) private Ambiente local;
    @Column(name = "data_plantio") private LocalDate dataPlantio;
    private Integer quantidade;
    private String observacoes;

    public enum Ambiente { VASO, VARANDA, QUINTAL, JARDIM }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public Long getPlantaId() { return plantaId; }
    public void setPlantaId(Long plantaId) { this.plantaId = plantaId; }
    public Ambiente getLocal() { return local; }
    public void setLocal(Ambiente local) { this.local = local; }
    public LocalDate getDataPlantio() { return dataPlantio; }
    public void setDataPlantio(LocalDate dataPlantio) { this.dataPlantio = dataPlantio; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}
