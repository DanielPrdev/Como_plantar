package com.example.plantas.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "regioes_clima_mensal")
@jakarta.persistence.IdClass(ClimaMensal.Id.class)
public class ClimaMensal {
    @jakarta.persistence.Id @Column(name = "regiao_id") private Long regiaoId;
    @jakarta.persistence.Id private Integer mes;
    private BigDecimal tmin;
    private BigDecimal tmax;
    @Column(name = "chuva_mm") private BigDecimal chuvaMm;
    @Column(name = "horas_sol") private BigDecimal horasSol;

    public static class Id implements Serializable {
        private Long regiaoId;
        private Integer mes;
    }

    public Long getRegiaoId() { return regiaoId; }
    public Integer getMes() { return mes; }
    public BigDecimal getTmin() { return tmin; }
    public BigDecimal getTmax() { return tmax; }
    public BigDecimal getChuvaMm() { return chuvaMm; }
    public BigDecimal getHorasSol() { return horasSol; }
}
