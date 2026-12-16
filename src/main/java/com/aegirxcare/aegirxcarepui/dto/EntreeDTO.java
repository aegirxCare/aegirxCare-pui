package com.aegirxcare.aegirxcarepui.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EntreeDTO {

    private Long id;
    private Integer numeroEntree;
    private LocalDateTime dateEntree;
    private String fournisseur;
    private String motif;
    private String magasin;
    private String uf;
    private String commentaire;
    private String statut;
    private LocalDateTime createdAt;
    private String createdBy;
    private boolean deleted;
    private List<LigneEntreeDTO> lignesEntree = new ArrayList<>();

    public EntreeDTO() {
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

    public String getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(String fournisseur) {
        this.fournisseur = fournisseur;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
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

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public List<LigneEntreeDTO> getLignesEntree() {
        return lignesEntree;
    }

    public void setLignesEntree(List<LigneEntreeDTO> lignesEntree) {
        this.lignesEntree = lignesEntree;
    }
}
