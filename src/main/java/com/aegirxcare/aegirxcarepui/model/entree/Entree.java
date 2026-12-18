package com.aegirxcare.aegirxcarepui.model.entree;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "entree", schema = "pui")
public class Entree {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_entree", nullable = false, unique = true)
    private Integer numeroEntree;

    @Column(name = "date_entree", nullable = false)
    private LocalDateTime dateEntree;

    @Column(name = "fournisseur", nullable = false, length = 150)
    private String fournisseur;

    @Column(name = "motif", nullable = false, length = 100)
    private String motif;

    @Column(name = "magasin", length = 100)
    private String magasin;

    @Column(name = "uf", length = 50)
    private String uf;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "statut", nullable = false, length = 50)
    private String statut = "BROUILLON";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @OneToMany(mappedBy = "entree", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("numeroLigne ASC")
    private List<LigneEntree> lignesEntree = new ArrayList<>();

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

    public List<LigneEntree> getLignesEntree() {
        return lignesEntree;
    }

    public void setLignesEntree(List<LigneEntree> lignesEntree) {
        this.lignesEntree = lignesEntree;
    }

    public void addLigneEntree(LigneEntree ligneEntree) {
        lignesEntree.add(ligneEntree);
        ligneEntree.setEntree(this);
    }

    public void removeLigneEntree(LigneEntree ligneEntree) {
        lignesEntree.remove(ligneEntree);
        ligneEntree.setEntree(null);
    }
}
