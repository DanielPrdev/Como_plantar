package com.example.plantas.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "plantas")
public class Planta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nome_comum") private String nomeComum;
    @Column(name = "nome_cientifico") private String nomeCientifico;
    private String descricao;
    private String rega;
    @Column(name = "luz_solar") private String luzSolar;
    @Column(name = "tipo_solo") private String tipoSolo;
    @Column(name = "tipo_vaso") private String tipoVaso;
    private String dificuldade;
    @Column(name = "imagem_url") private String imagemUrl;
    private Boolean comestivel;
    private Boolean toxica;
    private Boolean ativo;

    @Column(name = "temp_min_ideal") private BigDecimal tempMinIdeal;
    @Column(name = "temp_max_ideal") private BigDecimal tempMaxIdeal;
    @Enumerated(EnumType.STRING) @Column(name = "necessidade_agua") private Agua necessidadeAgua;
    @Enumerated(EnumType.STRING) @Column(name = "necessidade_sol") private Sol necessidadeSol;
    @Column(name = "ph_min") private BigDecimal phMin;
    @Column(name = "ph_max") private BigDecimal phMax;
    @Enumerated(EnumType.STRING) private Drenagem drenagem;
    @Enumerated(EnumType.STRING) @Column(name = "fertilidade_exigida") private Fertilidade fertilidadeExigida;

    public enum Agua { BAIXA, MEDIA, ALTA }
    public enum Sol { PLENO, MEIA_SOMBRA, DIFUSA }
    public enum Drenagem { BOA, UMIDA }
    public enum Fertilidade { BAIXA, MEDIA, ALTA }

    public Long getId() { return id; }
    public String getNomeComum() { return com.example.plantas.service.TextoReparoService.reparar(nomeComum); }
    public String getNomeCientifico() { return com.example.plantas.service.TextoReparoService.reparar(nomeCientifico); }
    public String getDescricao() { return com.example.plantas.service.TextoReparoService.reparar(descricao); }
    public String getRega() { return com.example.plantas.service.TextoReparoService.reparar(rega); }
    public String getLuzSolar() { return com.example.plantas.service.TextoReparoService.reparar(luzSolar); }
    public String getTipoSolo() { return com.example.plantas.service.TextoReparoService.reparar(tipoSolo); }
    public String getTipoVaso() { return com.example.plantas.service.TextoReparoService.reparar(tipoVaso); }
    public String getDificuldade() { return com.example.plantas.service.TextoReparoService.reparar(dificuldade); }
    public String getImagemUrl() { return imagemUrl; }
    public Boolean getComestivel() { return comestivel; }
    public Boolean getToxica() { return toxica; }
    public Boolean getAtivo() { return ativo; }
    public BigDecimal getTempMinIdeal() { return tempMinIdeal; }
    public BigDecimal getTempMaxIdeal() { return tempMaxIdeal; }
    public Agua getNecessidadeAgua() { return necessidadeAgua; }
    public Sol getNecessidadeSol() { return necessidadeSol; }
    public BigDecimal getPhMin() { return phMin; }
    public BigDecimal getPhMax() { return phMax; }
    public Drenagem getDrenagem() { return drenagem; }
    public Fertilidade getFertilidadeExigida() { return fertilidadeExigida; }
}
