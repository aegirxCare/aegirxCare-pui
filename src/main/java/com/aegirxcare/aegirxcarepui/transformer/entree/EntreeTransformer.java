package com.aegirxcare.aegirxcarepui.transformer.entree;

import com.aegirxcare.aegirxcarepui.dto.entree.EntreeDTO;
import com.aegirxcare.aegirxcarepui.dto.entree.LigneEntreeDTO;
import com.aegirxcare.aegirxcarepui.model.entree.Entree;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class EntreeTransformer {

    private final LigneEntreeTransformer ligneEntreeTransformer;

    public EntreeTransformer(LigneEntreeTransformer ligneEntreeTransformer) {
        this.ligneEntreeTransformer = ligneEntreeTransformer;
    }

    public EntreeDTO toDto(Entree entity) {
        return mapToDto(entity, Collections.emptyList());
    }

    public EntreeDTO toDtoWithLignes(Entree entity) {
        if (entity == null) {
            return null;
        }
        return mapToDto(entity, ligneEntreeTransformer.toDtoList(entity.getLignesEntree()));
    }

    public List<EntreeDTO> toDtoList(List<Entree> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        return entities.stream()
            .map(this::toDto)
            .toList();
    }

    public Entree toEntity(EntreeDTO dto) {
        if (dto == null) {
            return null;
        }

        Entree entity = new Entree();
        entity.setId(dto.id());
        entity.setNumeroEntree(dto.numeroEntree());
        entity.setDateEntree(dto.dateEntree());
        entity.setFournisseur(dto.fournisseur());
        entity.setMotif(dto.motif());
        entity.setMagasin(dto.magasin());
        entity.setUf(dto.uf());
        entity.setCommentaire(dto.commentaire());
        if (dto.statut() != null && !dto.statut().isBlank()) {
            entity.setStatut(dto.statut());
        }
        entity.setCreatedBy(dto.createdBy());
        entity.setDeleted(Boolean.TRUE.equals(dto.deleted()));
        return entity;
    }

    private EntreeDTO mapToDto(Entree entity, List<LigneEntreeDTO> lignes) {
        if (entity == null) {
            return null;
        }

        return new EntreeDTO(
            entity.getId(),
            entity.getNumeroEntree(),
            entity.getDateEntree(),
            entity.getFournisseur(),
            entity.getMotif(),
            entity.getMagasin(),
            entity.getUf(),
            entity.getCommentaire(),
            entity.getStatut(),
            entity.getCreatedAt(),
            entity.getCreatedBy(),
            entity.isDeleted(),
            lignes
        );
    }
}
