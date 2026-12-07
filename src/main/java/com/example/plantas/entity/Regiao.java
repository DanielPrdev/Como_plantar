package com.example.plantas.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "regioes")
public class Regiao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cidade;
    private String uf;
    @Column(name = "codigo_ibge") private String codigoIbge;
    private java.math.BigDecimal latitude;
    private java.math.BigDecimal longitude;
    private String bioma;
    private String koppen;
    @Column(name = "solo_classe") private String soloClasse;
    @Column(name = "solo_ph_min") private java.math.BigDecimal soloPhMin;
    @Column(name = "solo_ph_max") private java.math.BigDecimal soloPhMax;
    @Enumerated(EnumType.STRING) @Column(name = "solo_fertilidade") private Fertilidade soloFertilidade;
    @Enumerated(EnumType.STRING) @Column(name = "solo_drenagem") private Drenagem soloDrenagem;
    @Column(name = "solo_textura") private String soloTextura;
    private String fonte;

    public enum Fertilidade { BAIXA, MEDIA, ALTA }
    public enum Drenagem { BOA, UMIDA }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getUf() { return uf; }
    public java.math.BigDecimal getLatitude() { return latitude; }
    public java.math.BigDecimal getLongitude() { return longitude; }
    public String getBioma() { return bioma; }
    public String getKoppen() { return koppen; }
    public String getSoloClasse() { return soloClasse; }
    public java.math.BigDecimal getSoloPhMin() { return soloPhMin; }
    public java.math.BigDecimal getSoloPhMax() { return soloPhMax; }
    public Fertilidade getSoloFertilidade() { return soloFertilidade; }
    public Drenagem getSoloDrenagem() { return soloDrenagem; }
    public String getSoloTextura() { return soloTextura; }
}
