package com.aegirxcare.aegirxcarepui.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "fournisseur", schema = "pui")
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_fournisseur", nullable = false, length = 255)
    private String numeroFournisseur;

    @Column(name = "libelle_fournisseur", nullable = false, length = 255)
    private String libelleFournisseur;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroFournisseur() {
        return numeroFournisseur;
    }

    public void setNumeroFournisseur(String numeroFournisseur) {
        this.numeroFournisseur = numeroFournisseur;
    }

    public String getLibelleFournisseur() {
        return libelleFournisseur;
    }

    public void setLibelleFournisseur(String libelleFournisseur) {
        this.libelleFournisseur = libelleFournisseur;
    }
}
