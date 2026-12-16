package com.aegirxcare.aegirxcarepui.transformer;

import com.aegirxcare.aegirxcarepui.dto.EntreeDTO;
import com.aegirxcare.aegirxcarepui.model.Entree;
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
        return mapHeaderToDto(entity);
    }

    public EntreeDTO toDtoWithLignes(Entree entity) {
        EntreeDTO dto = mapHeaderToDto(entity);
        if (dto != null) {
            dto.setLignesEntree(ligneEntreeTransformer.toDtoList(entity.getLignesEntree()));
        }
        return dto;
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
        entity.setId(dto.getId());
        entity.setNumeroEntree(dto.getNumeroEntree());
        entity.setDateEntree(dto.getDateEntree());
        entity.setFournisseur(dto.getFournisseur());
        entity.setMotif(dto.getMotif());
        entity.setMagasin(dto.getMagasin());
        entity.setUf(dto.getUf());
        entity.setCommentaire(dto.getCommentaire());
        if (dto.getStatut() != null && !dto.getStatut().isBlank()) {
            entity.setStatut(dto.getStatut());
        }
        entity.setCreatedBy(dto.getCreatedBy());
        entity.setDeleted(dto.isDeleted());
        return entity;
    }

    private EntreeDTO mapHeaderToDto(Entree entity) {
        if (entity == null) {
            return null;
        }

        EntreeDTO dto = new EntreeDTO();
        dto.setId(entity.getId());
        dto.setNumeroEntree(entity.getNumeroEntree());
        dto.setDateEntree(entity.getDateEntree());
        dto.setFournisseur(entity.getFournisseur());
        dto.setMotif(entity.getMotif());
        dto.setMagasin(entity.getMagasin());
        dto.setUf(entity.getUf());
        dto.setCommentaire(entity.getCommentaire());
        dto.setStatut(entity.getStatut());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setDeleted(entity.isDeleted());
        return dto;
    }
}
