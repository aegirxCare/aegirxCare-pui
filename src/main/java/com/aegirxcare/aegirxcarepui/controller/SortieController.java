package com.aegirxcare.aegirxcarepui.controller;

import com.aegirxcare.aegirxcarepui.dto.sortie.SortieCriteria;
import com.aegirxcare.aegirxcarepui.dto.sortie.SortieDTO;
import com.aegirxcare.aegirxcarepui.dto.sortie.SortieSearchResponse;
import com.aegirxcare.aegirxcarepui.model.sortie.Sortie;
import com.aegirxcare.aegirxcarepui.transformer.sortie.SortieTransformer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
@Transactional(readOnly = true)
public class SortieController {

    @PersistenceContext
    private EntityManager entityManager;

    private final SortieTransformer sortieTransformer;
    private final LigneSortieController ligneSortieController;

    public SortieController(
            SortieTransformer sortieTransformer,
            LigneSortieController ligneSortieController) {
        this.sortieTransformer = sortieTransformer;
        this.ligneSortieController = ligneSortieController;
    }

    /**
     * Recherche les sorties non supprimées correspondant aux critères fournis avec
     * pagination et comptage total.
     */
    public SortieSearchResponse searchByCriteria(SortieCriteria criteria) {
        SortieCriteria safeCriteria = criteria != null
                ? criteria
                : new SortieCriteria(null, null, null, null, null, null, null, null, null, null, null, null, null);

        int offset = safeCriteria.safeOffset();
        int limit = safeCriteria.safeLimit();

        Map<String, Object> params = new HashMap<>();
        String whereClause = buildWhereClause(safeCriteria, params);

        StringBuilder dataHql = new StringBuilder();
        dataHql.append("SELECT s FROM Sortie s ");
        dataHql.append(whereClause);
        dataHql.append(" ORDER BY s.dateSortie DESC, s.id DESC");

        TypedQuery<Sortie> dataQuery = entityManager.createQuery(dataHql.toString(), Sortie.class);
        applyParameters(dataQuery, params);
        dataQuery.setFirstResult(offset);
        dataQuery.setMaxResults(limit);
        List<Sortie> items = dataQuery.getResultList();

        StringBuilder countHql = new StringBuilder();
        countHql.append("SELECT COUNT(s) FROM Sortie s ");
        countHql.append(whereClause);

        TypedQuery<Long> countQuery = entityManager.createQuery(countHql.toString(), Long.class);
        applyParameters(countQuery, params);
        long total = countQuery.getSingleResult();

        return new SortieSearchResponse(sortieTransformer.toDtoList(items), total, offset, limit);
    }

    /**
     * Construit dynamiquement la clause WHERE HQL et renseigne la map des
     * paramètres à partir des critères de recherche.
     */
    private String buildWhereClause(SortieCriteria criteria, Map<String, Object> params) {
        StringBuilder where = new StringBuilder();
        where.append("WHERE s.deleted = false");

        if (criteria.numeroSortie() != null) {
            where.append(" AND s.numeroSortie = :numeroSortie");
            params.put("numeroSortie", criteria.numeroSortie());
        }
        if (hasText(criteria.fournisseur())) {
            where.append(" AND LOWER(s.fournisseur) LIKE :fournisseur");
            params.put("fournisseur", toLikePattern(criteria.fournisseur()));
        }
        if (hasText(criteria.magasin())) {
            where.append(" AND LOWER(s.magasin) LIKE :magasin");
            params.put("magasin", toLikePattern(criteria.magasin()));
        }
        if (hasText(criteria.uf())) {
            where.append(" AND LOWER(s.uf) LIKE :uf");
            params.put("uf", toLikePattern(criteria.uf()));
        }
        if (hasText(criteria.motif())) {
            where.append(" AND LOWER(s.motif) LIKE :motif");
            params.put("motif", toLikePattern(criteria.motif()));
        }
        if (criteria.dateDebut() != null) {
            where.append(" AND s.dateSortie >= :dateDebut");
            params.put("dateDebut", criteria.dateDebut().atStartOfDay());
        }
        if (criteria.dateFin() != null) {
            where.append(" AND s.dateSortie < :dateFin");
            params.put("dateFin", criteria.dateFin().plusDays(1).atStartOfDay());
        }
        if (hasText(criteria.utilisateur())) {
            where.append(" AND LOWER(s.createdBy) LIKE :utilisateur");
            params.put("utilisateur", toLikePattern(criteria.utilisateur()));
        }

        boolean filterOnProduit = hasText(criteria.produit()) || criteria.estStupefiant() != null;

        if (filterOnProduit) {
            where.append(" AND EXISTS (SELECT 1 FROM LigneSortie l");
            where.append(" JOIN l.produit p");
            where.append(" WHERE l.sortie = s AND l.deleted = false AND p.deleted = false");

            if (hasText(criteria.produit())) {
                where.append(" AND (LOWER(p.dci) LIKE :produit");
                where.append(" OR LOWER(p.libelleTallman) LIKE :produit");
                where.append(" OR LOWER(p.codeUcd) LIKE :produit)");
                params.put("produit", toLikePattern(criteria.produit()));
            }
            if (criteria.estStupefiant() != null) {
                where.append(" AND p.estStupefiant = :estStupefiant");
                params.put("estStupefiant", criteria.estStupefiant());
            }
            where.append(")");
        }

        return where.toString();
    }

    /**
     * Récupère une sortie active par son identifiant avec ses lignes et les
     * produits associés.
     */
    public Optional<SortieDTO> findById(Long id) {
        return fetchSortieWithLignes(id).map(sortieTransformer::toDtoWithLignes);
    }

    /**
     * Charge une entrée active avec ses lignes et leurs produits en une seule
     * requête HQL.
     */
    private Optional<Sortie> fetchSortieWithLignes(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        StringBuilder hql = new StringBuilder();
        hql.append("SELECT DISTINCT s FROM Sortie s ");
        hql.append("LEFT JOIN FETCH s.lignesSortie l ");
        hql.append("LEFT JOIN FETCH l.produit ");
        hql.append("WHERE s.id = :id ");
        hql.append("AND s.deleted = false");

        List<Sortie> results = entityManager.createQuery(hql.toString(), Sortie.class)
                .setParameter("id", id)
                .getResultList();

        return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    }

    @Transactional
    public SortieDTO create(SortieDTO dto) {
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le corps de la requête est obligatoire.");
        }

        Sortie sortie = sortieTransformer.toEntity(dto);
        sortie.setId(null);
        sortie.setDeleted(false);

        if (sortie.getNumeroSortie() == null) {
            sortie.setNumeroSortie(nextNumeroSortie());
        }

        ligneSortieController.addLignesOnCreate(sortie, dto.lignesSortie());

        entityManager.persist(sortie);
        entityManager.flush();

        return sortieTransformer.toDtoWithLignes(sortie);
    }

    /**
     * Calcule le prochain numéro séquentiel disponible pour une nouvelle sortie.
     */
    private Integer nextNumeroSortie() {
        StringBuilder hql = new StringBuilder();
        hql.append("SELECT COALESCE(MAX(s.numeroSortie), 1000) + 1 ");
        hql.append("FROM Sortie s");

        return entityManager.createQuery(hql.toString(), Integer.class)
                .getSingleResult();
    }

    /**
     * Applique l'ensemble des paramètres nommés de la map sur la requête JPA
     * fournie.
     */
    private static void applyParameters(TypedQuery<?> query, Map<String, Object> params) {
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            query.setParameter(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Vérifie qu'une chaîne n'est ni nulle ni uniquement composée d'espaces.
     */
    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * Formate une chaîne en motif LIKE insensible à la casse entouré de jokers '%'.
     */
    private static String toLikePattern(String value) {
        return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }

    @Transactional
    public SortieDTO update(Long id, SortieDTO dto) {
        if (id == null || dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requête de mise à jour invalide.");
        }

        Sortie sortie = fetchSortieWithLignes(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sortie introuvable."));

        validateEditableHeaderAndLines(dto);
        String previousMagasin = sortie.getMagasin();
        applyHeaderUpdates(sortie, dto);
        ligneSortieController.syncLignesOnUpdate(sortie, previousMagasin, dto.lignesSortie());

        entityManager.flush();
        return sortieTransformer.toDtoWithLignes(sortie);
    }

    /**
     * Valide les champs obligatoires d'une sortie modifiable avant sa mise à jour.
     */
    private void validateEditableHeaderAndLines(SortieDTO dto) {
        if (!hasText(dto.fournisseur())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le fournisseur est obligatoire.");
        }
        if (!hasText(dto.motif())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le motif est obligatoire.");
        }
        if (dto.lignesSortie() == null || dto.lignesSortie().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Au moins une ligne de sortie est obligatoire.");
        }
    }

    /**
     * Applique les modifications autorisées sur l'entête d'une sortie ouverte.
     */
    private void applyHeaderUpdates(Sortie sortie, SortieDTO dto) {
        sortie.setFournisseur(dto.fournisseur().trim());
        sortie.setMotif(dto.motif().trim());
        sortie.setMagasin(hasText(dto.magasin()) ? dto.magasin().trim() : null);
        sortie.setUf(hasText(dto.uf()) ? dto.uf().trim() : null);
        sortie.setCommentaire(hasText(dto.commentaire()) ? dto.commentaire().trim() : null);
        if (dto.dateSortie() != null) {
            sortie.setDateSortie(dto.dateSortie());
        }
    }
}
