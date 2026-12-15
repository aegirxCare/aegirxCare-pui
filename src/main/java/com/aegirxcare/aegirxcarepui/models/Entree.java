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
@Table(name = "entree", schema = "pui")
public class Entree {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_entree", nullable = false)
    private Integer numeroEntree;

    @Column(name = "date_entree", nullable = false)
    private LocalDateTime dateEntree;

    @Column(name = "motif", nullable = false, length = 100)
    private String motif;

    @Column(name = "commande_id")
    private Long commandeId;

    @Column(name = "numero_commande", length = 100)
    private String numeroCommande;

    @Column(name = "fournisseur", nullable = false, length = 150)
    private String fournisseur;

    @Column(name = "magasin", length = 100)
    private String magasin;

    @Column(name = "uf", length = 50)
    private String uf;

    @Column(name = "transporteur", length = 100)
    private String transporteur;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "statut", nullable = false, length = 50)
    private String statut = "BROUILLON";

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

    @Column(name = "verrou_uti", length = 100)
    private String verrouUti;

    @Column(name = "verrou_date")
    private LocalDateTime verrouDate;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    public Entree() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        if (this.dateEntree == null) {
            this.dateEntree = now;
        }
        if (this.statut == null || this.statut.isBlank()) {
            this.statut = "BROUILLON";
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

    public Integer getNumeroEntree() {
        return numeroEntree;
    }

    public void setNumeroEntree(Integer numeroEntree) {
        this.numeroEntree = numeroEntree;
    }

    public LocalDateTime getDateEntree() {
        return dateEntree;
    }

    public void setDateEntree(LocalDateTime dateEntree) {
        this.dateEntree = dateEntree;
    }

    public String getNumeroBl() {
        return numeroBl;
    }

    public void setNumeroBl(String numeroBl) {
        this.numeroBl = numeroBl;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public Long getCommandeId() {
        return commandeId;
    }

    public void setCommandeId(Long commandeId) {
        this.commandeId = commandeId;
    }

    public String getNumeroCommande() {
        return numeroCommande;
    }

    public void setNumeroCommande(String numeroCommande) {
        this.numeroCommande = numeroCommande;
    }

    public String getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(String fournisseur) {
        this.fournisseur = fournisseur;
    }

    public String getMagasin() {
        return magasin;
    }

    public void setMagasin(String magasin) {
        this.magasin = magasin;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    public String getTransporteur() {
        return transporteur;
    }

    public void setTransporteur(String transporteur) {
        this.transporteur = transporteur;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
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

    public String getVerrouUti() {
        return verrouUti;
    }

    public void setVerrouUti(String verrouUti) {
        this.verrouUti = verrouUti;
    }

    public LocalDateTime getVerrouDate() {
        return verrouDate;
    }

    public void setVerrouDate(LocalDateTime verrouDate) {
        this.verrouDate = verrouDate;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
