package com.aegirxcare.aegirxcarepui.dto.entree;

import java.time.LocalDateTime;
import java.util.List;

public record EntreeDTO(
    Long id,
    Integer numeroEntree,
    LocalDateTime dateEntree,
    String fournisseur,
    String motif,
    String magasin,
    String uf,
    String commentaire,
    String statut,
    LocalDateTime createdAt,
    String createdBy,
    boolean deleted,
    List<LigneEntreeDTO> lignesEntree
) {}
