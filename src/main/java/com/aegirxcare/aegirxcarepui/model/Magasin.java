package com.aegirxcare.aegirxcarepui.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "magasin", schema = "pui")
public class Magasin {
        
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_magasin", nullable = false, length = 255)
    private String numeroMagasin;

    @Column(name = "libelle_magasin", nullable = false, length = 255)
    private String libelleMagasin;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroMagasin() {
        return numeroMagasin;
    }

    public void setNumeroMagasin(String numeroMagasin) {
        this.numeroMagasin = numeroMagasin;
    }

    public String getLibelleMagasin() {
        return libelleMagasin;
    }

    public void setLibelleMagasin(String libelleMagasin) {
        this.libelleMagasin = libelleMagasin;
    }
}
