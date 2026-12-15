package com.aegirxcare.aegirxcarepui.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "produit", schema = "pui")
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_ucd", nullable = false, length = 32)
    private String codeUcd;

    @Column(name = "dci", nullable = false, length = 255)
    private String dci;

    @Column(name = "libelle_tallman", nullable = false, length = 255)
    private String libelleTallman;

    @Column(name = "forme_galenique", length = 100)
    private String formeGalenique;

    @Column(name = "dosage", length = 100)
    private String dosage;

    @Column(name = "unite", nullable = false, length = 50)
    private String unite;

    @Column(name = "seuil_min", nullable = false)
    private Integer seuilMin = 0;

    @Column(name = "est_stupefiant", nullable = false)
    private boolean estStupefiant = false;

    @Column(name = "est_lasa", nullable = false)
    private boolean estLasa = false;

    @Column(name = "est_haut_risque", nullable = false)
    private boolean estHautRisque = false;

    @Column(name = "alternative_therapeutique", columnDefinition = "TEXT")
    private String alternativeTherapeutique;

    @Column(name = "ej_creation", nullable = false, length = 50)
    private String ejCreation = "DEFAULT";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    public Produit() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.seuilMin == null) {
            this.seuilMin = 0;
        }
        if (this.ejCreation == null || this.ejCreation.isBlank()) {
            this.ejCreation = "DEFAULT";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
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

    public String getFormeGalenique() {
        return formeGalenique;
    }

    public void setFormeGalenique(String formeGalenique) {
        this.formeGalenique = formeGalenique;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getUnite() {
        return unite;
    }

    public void setUnite(String unite) {
        this.unite = unite;
    }

    public Integer getSeuilMin() {
        return seuilMin;
    }

    public void setSeuilMin(Integer seuilMin) {
        this.seuilMin = seuilMin;
    }

    public boolean isEstStupefiant() {
        return estStupefiant;
    }

    public void setEstStupefiant(boolean estStupefiant) {
        this.estStupefiant = estStupefiant;
    }

    public boolean isEstLasa() {
        return estLasa;
    }

    public void setEstLasa(boolean estLasa) {
        this.estLasa = estLasa;
    }

    public boolean isEstHautRisque() {
        return estHautRisque;
    }

    public void setEstHautRisque(boolean estHautRisque) {
        this.estHautRisque = estHautRisque;
    }

    public String getAlternativeTherapeutique() {
        return alternativeTherapeutique;
    }

    public void setAlternativeTherapeutique(String alternativeTherapeutique) {
        this.alternativeTherapeutique = alternativeTherapeutique;
    }

    public String getEjCreation() {
        return ejCreation;
    }

    public void setEjCreation(String ejCreation) {
        this.ejCreation = ejCreation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
