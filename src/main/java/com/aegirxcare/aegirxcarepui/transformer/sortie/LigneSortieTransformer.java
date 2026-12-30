package com.aegirxcare.aegirxcarepui.transformer.sortie;

import com.aegirxcare.aegirxcarepui.dto.sortie.LigneSortieDTO;
import com.aegirxcare.aegirxcarepui.model.Produit;
import com.aegirxcare.aegirxcarepui.model.sortie.LigneSortie;
import com.aegirxcare.aegirxcarepui.model.sortie.Sortie;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class LigneSortieTransformer {

    public LigneSortieDTO toDto(LigneSortie entity) {
        if (entity == null) {
            return null;
        }

        Produit produit = entity.getProduit();
        return new LigneSortieDTO(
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

    public List<LigneSortieDTO> toDtoList(List<LigneSortie> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        return entities.stream()
            .filter(ligne -> ligne != null && !ligne.isDeleted())
            .map(this::toDto)
            .toList();
    }

    public LigneSortie toEntity(LigneSortieDTO dto, Produit produit) {
        if (dto == null) {
            return null;
        }

        LigneSortie entity = new LigneSortie();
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
