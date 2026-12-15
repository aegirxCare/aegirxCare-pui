package com.aegirxcare.aegirxcarepui.dto;

import java.time.LocalDate;

public record EntreeCriteria(
    Integer numeroEntree,
    String numeroCommande,
    String numeroBl,
    String fournisseur,
    String produit,
    String numeroLot,
    String magasin,
    String uf,
    String motif,
    String statut,
    Boolean estStupefiant,
    LocalDate dateDebut,
    LocalDate dateFin,
    String utilisateur,
    Integer offset,
    Integer limit
) {
    private static final int DEFAULT_LIMIT = 20;
    private static final int MAX_LIMIT = 100;

    public int safeOffset() {
        return (offset == null || offset < 0) ? 0 : offset;
    }

    public int safeLimit() {
        if (limit == null || limit <= 0) {
            return DEFAULT_LIMIT;
        }
        return Math.min(limit, MAX_LIMIT);
    }
}
