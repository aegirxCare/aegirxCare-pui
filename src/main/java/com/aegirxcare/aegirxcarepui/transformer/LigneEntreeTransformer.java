package com.aegirxcare.aegirxcarepui.transformer;

import com.aegirxcare.aegirxcarepui.dto.LigneEntreeDTO;
import com.aegirxcare.aegirxcarepui.model.LigneEntree;
import com.aegirxcare.aegirxcarepui.model.Produit;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class LigneEntreeTransformer {

    public LigneEntreeDTO toDto(LigneEntree entity) {
        if (entity == null) {
            return null;
        }

        LigneEntreeDTO dto = new LigneEntreeDTO();
        dto.setId(entity.getId());
        dto.setNumeroLigne(entity.getNumeroLigne());

        Produit produit = entity.getProduit();
        if (produit != null) {
            dto.setProduitId(produit.getId());
            dto.setProduitCodeUcd(produit.getCodeUcd());
            dto.setProduitDci(produit.getDci());
            dto.setProduitLibelleTallman(produit.getLibelleTallman());
            dto.setProduitUnite(produit.getUnite());
        }

        dto.setQuantite(entity.getQuantite());
        dto.setStockage(entity.getStockage());
        dto.setCodeUf(entity.getCodeUf());
        dto.setDeleted(entity.isDeleted());
        return dto;
    }

    public List<LigneEntreeDTO> toDtoList(List<LigneEntree> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        return entities.stream()
            .filter(ligne -> ligne != null && !ligne.isDeleted())
            .map(this::toDto)
            .toList();
    }

    public LigneEntree toEntity(LigneEntreeDTO dto, Produit produit) {
        if (dto == null) {
            return null;
        }

        LigneEntree entity = new LigneEntree();
        entity.setId(dto.getId());
        entity.setNumeroLigne(dto.getNumeroLigne());
        entity.setProduit(produit);
        entity.setQuantite(dto.getQuantite());
        entity.setStockage(dto.getStockage());
        entity.setCodeUf(dto.getCodeUf());
        entity.setDeleted(dto.isDeleted());
        return entity;
    }
}
