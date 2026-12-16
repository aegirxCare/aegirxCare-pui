package com.aegirxcare.aegirxcarepui.dto;

public class LigneEntreeDTO {

    private Long id;
    private Integer numeroLigne;
    private Long produitId;
    private String produitCodeUcd;
    private String produitDci;
    private String produitLibelleTallman;
    private String produitUnite;
    private Integer quantite;
    private String stockage;
    private String codeUf;
    private boolean deleted;

    public LigneEntreeDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNumeroLigne() {
        return numeroLigne;
    }

    public void setNumeroLigne(Integer numeroLigne) {
        this.numeroLigne = numeroLigne;
    }

    public Long getProduitId() {
        return produitId;
    }

    public void setProduitId(Long produitId) {
        this.produitId = produitId;
    }

    public String getProduitCodeUcd() {
        return produitCodeUcd;
    }

    public void setProduitCodeUcd(String produitCodeUcd) {
        this.produitCodeUcd = produitCodeUcd;
    }

    public String getProduitDci() {
        return produitDci;
    }

    public void setProduitDci(String produitDci) {
        this.produitDci = produitDci;
    }

    public String getProduitLibelleTallman() {
        return produitLibelleTallman;
    }

    public void setProduitLibelleTallman(String produitLibelleTallman) {
        this.produitLibelleTallman = produitLibelleTallman;
    }

    public String getProduitUnite() {
        return produitUnite;
    }

    public void setProduitUnite(String produitUnite) {
        this.produitUnite = produitUnite;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public String getStockage() {
        return stockage;
    }

    public void setStockage(String stockage) {
        this.stockage = stockage;
    }

    public String getCodeUf() {
        return codeUf;
    }

    public void setCodeUf(String codeUf) {
        this.codeUf = codeUf;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
