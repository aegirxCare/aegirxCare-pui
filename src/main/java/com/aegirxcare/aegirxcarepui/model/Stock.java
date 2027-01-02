package com.aegirxcare.aegirxcarepui.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stocks", schema = "pui")
public class Stock {
        
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quantite", nullable = false)
    private Integer quantite;

    @Column(name = "numero_magasin", nullable = false, length = 255)
    private String numeroMagasin;

    @Column(name = "code_ucd", nullable = false, length = 255)
    private String codeUCD;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public String getNumeroMagasin() {
        return numeroMagasin;
    }

    public void setNumeroMagasin(String numeroMagasin) {
        this.numeroMagasin = numeroMagasin;
    }

    public String getCodeUCD() {
        return codeUCD;
    }

    public void setCodeUCD(String codeUCD) {
        this.codeUCD = codeUCD;
    }
}
