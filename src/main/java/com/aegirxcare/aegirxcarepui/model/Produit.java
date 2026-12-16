package com.aegirxcare.aegirxcarepui.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "produit", schema = "pui")
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_ucd", nullable = false, unique = true, length = 32)
    private String codeUcd;

    @Column(name = "dci", nullable = false, length = 255)
    private String dci;

    @Column(name = "libelle_tallman", nullable = false, length = 255)
    private String libelleTallman;

    @Column(name = "unite", nullable = false, length = 50)
    private String unite;

    @Column(name = "est_stupefiant", nullable = false)
    private boolean estStupefiant = false;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    public Produit() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodeUcd() {
        return codeUcd;
    }

    public void setCodeUcd(String codeUcd) {
        this.codeUcd = codeUcd;
    }

    public String getDci() {
        return dci;
    }

    public void setDci(String dci) {
        this.dci = dci;
    }

    public String getLibelleTallman() {
        return libelleTallman;
    }

    public void setLibelleTallman(String libelleTallman) {
        this.libelleTallman = libelleTallman;
    }

    public String getUnite() {
        return unite;
    }

    public void setUnite(String unite) {
        this.unite = unite;
    }

    public boolean isEstStupefiant() {
        return estStupefiant;
    }

    public void setEstStupefiant(boolean estStupefiant) {
        this.estStupefiant = estStupefiant;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
