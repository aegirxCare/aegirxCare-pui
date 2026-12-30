package com.aegirxcare.aegirxcarepui.transformer.sortie;

import com.aegirxcare.aegirxcarepui.dto.sortie.LigneSortieDTO;
import com.aegirxcare.aegirxcarepui.dto.sortie.SortieDTO;
import com.aegirxcare.aegirxcarepui.model.sortie.Sortie;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class SortieTransformer {

    private final LigneSortieTransformer ligneSortieTransformer;

    public SortieTransformer(LigneSortieTransformer ligneSortieTransformer) {
        this.ligneSortieTransformer = ligneSortieTransformer;
    }

    public SortieDTO toDto(Sortie entity) {
        return mapToDto(entity, Collections.emptyList());
    }

    public SortieDTO toDtoWithLignes(Sortie entity) {
        if (entity == null) {
            return null;
        }
        return mapToDto(entity, ligneSortieTransformer.toDtoList(entity.getLignesSortie()));
    }

    public List<SortieDTO> toDtoList(List<Sortie> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        return entities.stream()
            .map(this::toDto)
            .toList();
    }

    public Sortie toEntity(SortieDTO dto) {
        if (dto == null) {
            return null;
        }

        Sortie entity = new Sortie();
        entity.setId(dto.id());
        entity.setNumeroSortie(dto.numeroSortie());
        entity.setDateSortie(dto.dateSortie());
        entity.setFournisseur(dto.fournisseur());
        entity.setMotif(dto.motif());
        entity.setMagasin(dto.magasin());
        entity.setUf(dto.uf());
        entity.setCommentaire(dto.commentaire());
        entity.setCreatedBy(dto.createdBy());
        entity.setDeleted(Boolean.TRUE.equals(dto.deleted()));
        return entity;
    }

    private SortieDTO mapToDto(Sortie entity, List<LigneSortieDTO> lignes) {
        if (entity == null) {
            return null;
        }

        return new SortieDTO(
            entity.getId(),
            entity.getNumeroSortie(),
            entity.getDateSortie(),
            entity.getFournisseur(),
            entity.getMotif(),
            entity.getMagasin(),
            entity.getUf(),
            entity.getCommentaire(),
            entity.getCreatedAt(),
            entity.getCreatedBy(),
            entity.isDeleted(),
            lignes
        );
    }
}
