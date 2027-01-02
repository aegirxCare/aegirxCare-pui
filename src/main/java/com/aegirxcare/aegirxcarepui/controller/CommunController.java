package com.aegirxcare.aegirxcarepui.controller;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.aegirxcare.aegirxcarepui.dto.CodeLibelleDTO;
import com.aegirxcare.aegirxcarepui.model.Fournisseur;
import com.aegirxcare.aegirxcarepui.model.Magasin;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Component
@Transactional(readOnly = true)
public class CommunController {

    @PersistenceContext
    private EntityManager entityManager;

    public CommunController() {

    }

    public List<CodeLibelleDTO> searchMagasin(String params) {
        boolean hasFilter = params != null && !params.isBlank();

        StringBuilder hqlQuery = new StringBuilder(
                "SELECT m FROM Magasin m");

        if (hasFilter) {
            hqlQuery.append(
                    " WHERE LOWER(m.numeroMagasin) LIKE :query OR LOWER(m.libelleMagasin) LIKE :query");
        }
        hqlQuery.append(" ORDER BY m.numeroMagasin ASC");

        TypedQuery<Magasin> query = entityManager.createQuery(hqlQuery.toString(), Magasin.class);
        if (hasFilter) {
            query.setParameter("query", "%" + params.trim().toLowerCase(Locale.ROOT) + "%");
        }

        return query.getResultList().stream()
                .map(m -> new CodeLibelleDTO(m.getNumeroMagasin(), m.getLibelleMagasin()))
                .toList();
    }

    public Map<String, List<CodeLibelleDTO>> searchMagasinByCode(List<String> params) {
        boolean hasCode = params != null && !params.isEmpty();

        StringBuilder hqlQuery = new StringBuilder(
                "SELECT m FROM Magasin m");

        if (hasCode) {
            hqlQuery.append(" WHERE m.numeroMagasin IN :codes");
        }
        hqlQuery.append(" ORDER BY m.numeroMagasin ASC");

        TypedQuery<Magasin> query = entityManager.createQuery(hqlQuery.toString(), Magasin.class);

        if (hasCode) {
            query.setParameter("codes", params);
        }

        return query.getResultList().stream()
            .collect(Collectors.groupingBy(
                Magasin::getNumeroMagasin,
                Collectors.mapping(
                    m -> new CodeLibelleDTO(m.getNumeroMagasin(), m.getLibelleMagasin()),
                    Collectors.toList())));
    }

    public List<CodeLibelleDTO> searchFournisseur(String params) {
        boolean hasFilter = params != null && !params.isBlank();

        StringBuilder hqlQuery = new StringBuilder(
                "SELECT f FROM Fournisseur f");

        if (hasFilter) {
            hqlQuery.append(
                    " WHERE LOWER(f.numeroFournisseur) LIKE :query OR LOWER(f.libelleFournisseur) LIKE :query");
        }
        hqlQuery.append(" ORDER BY f.numeroFournisseur ASC");

        TypedQuery<Fournisseur> query = entityManager.createQuery(hqlQuery.toString(), Fournisseur.class);
        if (hasFilter) {
            query.setParameter("query", "%" + params.trim().toLowerCase(Locale.ROOT) + "%");
        }

        return query.getResultList().stream()
                .map(f -> new CodeLibelleDTO(f.getNumeroFournisseur(), f.getLibelleFournisseur()))
                .toList();
    }
}
