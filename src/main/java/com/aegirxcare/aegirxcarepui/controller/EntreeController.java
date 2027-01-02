package com.aegirxcare.aegirxcarepui.controller;

import com.aegirxcare.aegirxcarepui.dto.entree.EntreeCriteria;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeDTO;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeSearchResponse;
import com.aegirxcare.aegirxcarepui.model.entree.Entree;
import com.aegirxcare.aegirxcarepui.transformer.entree.EntreeTransformer;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Component
@Transactional(readOnly = true)
public class EntreeController {

    @PersistenceContext
    private EntityManager entityManager;

    private final EntreeTransformer entreeTransformer;
    private final LigneEntreeController ligneEntreeController;

    public EntreeController(
            EntreeTransformer entreeTransformer,
            LigneEntreeController ligneEntreeController) {
        this.entreeTransformer = entreeTransformer;
        this.ligneEntreeController = ligneEntreeController;
    }

    /**
     * Recherche les entrées non supprimées correspondant aux critères fournis avec
     * pagination et comptage total.
     */
    public EntreeSearchResponse searchByCriteria(EntreeCriteria criteria) {
        EntreeCriteria safeCriteria = criteria != null
                ? criteria
                : new EntreeCriteria(null, null, null, null, null, null, null, null, null, null, null, null, null);

        int offset = safeCriteria.safeOffset();
        int limit = safeCriteria.safeLimit();

        Map<String, Object> params = new HashMap<>();
        String whereClause = buildWhereClause(safeCriteria, params);

        StringBuilder dataHql = new StringBuilder();
        dataHql.append("SELECT e FROM Entree e ");
        dataHql.append(whereClause);
        dataHql.append(" ORDER BY e.dateEntree DESC, e.id DESC");

        TypedQuery<Entree> dataQuery = entityManager.createQuery(dataHql.toString(), Entree.class);
        applyParameters(dataQuery, params);
        dataQuery.setFirstResult(offset);
        dataQuery.setMaxResults(limit);
        List<Entree> items = dataQuery.getResultList();

        StringBuilder countHql = new StringBuilder();
        countHql.append("SELECT COUNT(e) FROM Entree e ");
        countHql.append(whereClause);

        TypedQuery<Long> countQuery = entityManager.createQuery(countHql.toString(), Long.class);
        applyParameters(countQuery, params);
        long total = countQuery.getSingleResult();

        return new EntreeSearchResponse(entreeTransformer.toDtoList(items), total, offset, limit);
    }

    /**
     * Récupère une entrée active par son identifiant avec ses lignes et les
     * produits associés.
     */
    public Optional<EntreeDTO> findById(Long id) {
        return fetchEntreeWithLignes(id).map(entreeTransformer::toDtoWithLignes);
    }

    /**
     * Crée et persiste une nouvelle entrée ainsi que ses lignes après résolution
     * des produits associés.
     */
    @Transactional
    public EntreeDTO create(EntreeDTO dto) {
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le corps de la requête est obligatoire.");
        }

        Entree entree = entreeTransformer.toEntity(dto);
        entree.setId(null);
        entree.setDeleted(false);

        if (entree.getNumeroEntree() == null) {
            entree.setNumeroEntree(nextNumeroEntree());
        }

        ligneEntreeController.addLignesOnCreate(entree, dto.lignesEntree());

        entityManager.persist(entree);
        entityManager.flush();

        return entreeTransformer.toDtoWithLignes(entree);
    }

    /**
     * Met à jour une entrée existante selon son statut (verrouillée si annulée,
     * commentaire seul si réceptionnée, complète sinon).
     */
    @Transactional
    public EntreeDTO update(Long id, EntreeDTO dto) {
        if (id == null || dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requête de mise à jour invalide.");
        }

        Entree entree = fetchEntreeWithLignes(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entrée introuvable."));

        String currentStatut = entree.getStatut() != null
                ? entree.getStatut().trim().toUpperCase(Locale.ROOT)
                : "BROUILLON";

        if ("ANNULEE".equals(currentStatut)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Une entrée annulée ne peut plus être modifiée.");
        }

        if ("RECEPTIONNEE".equals(currentStatut)) {
            entree.setCommentaire(dto.commentaire());
            entityManager.flush();
            return entreeTransformer.toDtoWithLignes(entree);
        }

        validateEditableHeaderAndLines(dto);
        String previousMagasin = entree.getMagasin();
        applyHeaderUpdates(entree, dto);
        ligneEntreeController.syncLignesOnUpdate(entree, previousMagasin, dto.lignesEntree());

        entityManager.flush();
        return entreeTransformer.toDtoWithLignes(entree);
    }

    /**
     * Charge une entrée active avec ses lignes et leurs produits en une seule
     * requête HQL.
     */
    private Optional<Entree> fetchEntreeWithLignes(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        StringBuilder hql = new StringBuilder();
        hql.append("SELECT DISTINCT e FROM Entree e ");
        hql.append("LEFT JOIN FETCH e.lignesEntree l ");
        hql.append("LEFT JOIN FETCH l.produit ");
        hql.append("WHERE e.id = :id ");
        hql.append("AND e.deleted = false");

        List<Entree> results = entityManager.createQuery(hql.toString(), Entree.class)
                .setParameter("id", id)
                .getResultList();

        return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    }

    /**
     * Valide les champs obligatoires d'une entrée modifiable avant sa mise à jour.
     */
    private void validateEditableHeaderAndLines(EntreeDTO dto) {
        if (!hasText(dto.fournisseur())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le fournisseur est obligatoire.");
        }
        if (!hasText(dto.motif())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le motif est obligatoire.");
        }
        if (dto.lignesEntree() == null || dto.lignesEntree().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Au moins une ligne d'entrée est obligatoire.");
        }
    }

    /**
     * Applique les modifications autorisées sur l'entête d'une entrée ouverte.
     */
    private void applyHeaderUpdates(Entree entree, EntreeDTO dto) {
        entree.setFournisseur(dto.fournisseur().trim());
        entree.setMotif(dto.motif().trim());
        entree.setMagasin(hasText(dto.magasin()) ? dto.magasin().trim() : null);
        entree.setUf(hasText(dto.uf()) ? dto.uf().trim() : null);
        entree.setCommentaire(hasText(dto.commentaire()) ? dto.commentaire().trim() : null);
        if (dto.dateEntree() != null) {
            entree.setDateEntree(dto.dateEntree());
        }
        if (hasText(dto.statut())) {
            entree.setStatut(dto.statut().trim().toUpperCase(Locale.ROOT));
        }
    }

    /**
     * Calcule le prochain numéro séquentiel disponible pour une nouvelle entrée.
     */
    private Integer nextNumeroEntree() {
        StringBuilder hql = new StringBuilder();
        hql.append("SELECT COALESCE(MAX(e.numeroEntree), 1000) + 1 ");
        hql.append("FROM Entree e");

        return entityManager.createQuery(hql.toString(), Integer.class)
                .getSingleResult();
    }

    /**
     * Construit dynamiquement la clause WHERE HQL et renseigne la map des
     * paramètres à partir des critères de recherche.
     */
    private String buildWhereClause(EntreeCriteria criteria, Map<String, Object> params) {
        StringBuilder where = new StringBuilder();
        where.append("WHERE e.deleted = false AND UPPER(e.statut) NOT IN (:excludedStatuts)");

        params.put("excludedStatuts", List.of("ANNULEE", "BROUILLON"));

        if (criteria.numeroEntree() != null) {
            where.append(" AND e.numeroEntree = :numeroEntree");
            params.put("numeroEntree", criteria.numeroEntree());
        }
        if (hasText(criteria.fournisseur())) {
            where.append(" AND LOWER(e.fournisseur) LIKE :fournisseur");
            params.put("fournisseur", toLikePattern(criteria.fournisseur()));
        }
        if (hasText(criteria.magasin())) {
            where.append(" AND LOWER(e.magasin) LIKE :magasin");
            params.put("magasin", toLikePattern(criteria.magasin()));
        }
        if (hasText(criteria.uf())) {
            where.append(" AND LOWER(e.uf) LIKE :uf");
            params.put("uf", toLikePattern(criteria.uf()));
        }
        if (hasText(criteria.motif())) {
            where.append(" AND LOWER(e.motif) LIKE :motif");
            params.put("motif", toLikePattern(criteria.motif()));
        }
        if (hasText(criteria.statut())) {
            where.append(" AND UPPER(e.statut) = :statut");
            params.put("statut", criteria.statut().trim().toUpperCase(Locale.ROOT));
        }
        if (criteria.dateDebut() != null) {
            where.append(" AND e.dateEntree >= :dateDebut");
            params.put("dateDebut", criteria.dateDebut().atStartOfDay());
        }
        if (criteria.dateFin() != null) {
            where.append(" AND e.dateEntree < :dateFin");
            params.put("dateFin", criteria.dateFin().plusDays(1).atStartOfDay());
        }
        if (hasText(criteria.utilisateur())) {
            where.append(" AND LOWER(e.createdBy) LIKE :utilisateur");
            params.put("utilisateur", toLikePattern(criteria.utilisateur()));
        }

        boolean filterOnProduit = hasText(criteria.produit()) || criteria.estStupefiant() != null;

        if (filterOnProduit) {
            where.append(" AND EXISTS (SELECT 1 FROM LigneEntree l");
            where.append(" JOIN l.produit p");
            where.append(" WHERE l.entree = e AND l.deleted = false AND p.deleted = false");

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
}
