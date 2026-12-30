package com.aegirxcare.aegirxcarepui.transformer.entree;

import com.aegirxcare.aegirxcarepui.dto.entree.LigneEntreeDTO;
import com.aegirxcare.aegirxcarepui.model.Produit;
import com.aegirxcare.aegirxcarepui.model.entree.LigneEntree;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class LigneEntreeTransformer {

    public LigneEntreeDTO toDto(LigneEntree entity) {
        if (entity == null) {
            return null;
        }

        Produit produit = entity.getProduit();
        return new LigneEntreeDTO(
            entity.getId(),
            entity.getNumeroLigne(),
            produit != null ? produit.getId() : null,
            produit != null ? produit.getCodeUcd() : null,
            produit != null ? produit.getDci() : null,
            produit != null ? produit.getLibelleTallman() : null,
            produit != null ? produit.getUnite() : null,
            entity.getQuantite(),
            entity.getStockage(),
            entity.getCodeUf(),
            entity.isDeleted()
        );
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
        entity.setId(dto.id());
        entity.setNumeroLigne(dto.numeroLigne());
        entity.setProduit(produit);
        entity.setQuantite(dto.quantite());
        entity.setStockage(dto.stockage());
        entity.setCodeUf(dto.codeUf());
        entity.setDeleted(Boolean.TRUE.equals(dto.deleted()));
        return entity;
    }
}
