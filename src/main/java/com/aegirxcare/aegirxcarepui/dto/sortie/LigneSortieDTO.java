package com.aegirxcare.aegirxcarepui.dto.sortie;

public record LigneSortieDTO(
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
