package com.aegirxcare.aegirxcarepui.model.sortie;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

@Entity
@Table(name = "sortie", schema = "pui")
public class Sortie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_sortie", nullable = false, unique = true)
    private Integer numeroSortie;

    @Column(name = "date_sortie", nullable = false)
    private LocalDateTime dateSortie;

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

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @OneToMany(mappedBy = "sortie", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("numeroLigne ASC")
    private List<LigneSortie> lignesSortie = new ArrayList<>();


    public Sortie(){
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        if (this.dateSortie == null) {
            this.dateSortie = now;
        }
    }

     public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNumeroSortie() {
        return numeroSortie;
    }

    public void setNumeroSortie(Integer numeroSortie) {
        this.numeroSortie = numeroSortie;
    }

    public LocalDateTime getDateSortie() {
        return dateSortie;
    }

    public void setDateSortie(LocalDateTime dateSortie) {
        this.dateSortie = dateSortie;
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

    public List<LigneSortie> getLignesSortie() {
        return lignesSortie;
    }

    public void setLignesSortie(List<LigneSortie> lignesSortie) {
        this.lignesSortie = lignesSortie;
    }

    public void addLigneSortie(LigneSortie ligneSortie) {
        lignesSortie.add(ligneSortie);
        ligneSortie.setSortie(this);
    }

    public void removeLigneSortie(LigneSortie ligneSortie) {
        lignesSortie.remove(ligneSortie);
        ligneSortie.setSortie(null);
    }

}
