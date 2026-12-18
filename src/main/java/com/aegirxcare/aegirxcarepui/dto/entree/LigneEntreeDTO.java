package com.aegirxcare.aegirxcarepui.dto.entree;

public record LigneEntreeDTO(
    Long id,
    Integer numeroLigne,
    Long produitId,
    String produitCodeUcd,
    String produitDci,
    String produitLibelleTallman,
    String produitUnite,
    Integer quantite,
    String stockage,
    String codeUf,
    boolean deleted
) {}
