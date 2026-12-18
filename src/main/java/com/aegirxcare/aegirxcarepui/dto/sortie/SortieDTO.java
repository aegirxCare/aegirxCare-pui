package com.aegirxcare.aegirxcarepui.dto.sortie;

import java.time.LocalDateTime;
import java.util.List;

public record SortieDTO(
    Long id,
    Integer numeroSortie,
    LocalDateTime dateSortie,
    String fournisseur,
    String motif,
    String magasin,
    String uf,
    String commentaire,
    LocalDateTime createdAt,
    String createdBy,
    boolean deleted,
    List<LigneSortieDTO> lignesSortie
) {}
