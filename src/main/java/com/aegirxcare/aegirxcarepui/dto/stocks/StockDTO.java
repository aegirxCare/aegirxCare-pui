package com.aegirxcare.aegirxcarepui.dto.stocks;

import com.aegirxcare.aegirxcarepui.dto.CodeLibelleDTO;

public record StockDTO(
    Long id,
    Integer quantite,
    CodeLibelleDTO magasin,
    CodeLibelleDTO produit
) {}
