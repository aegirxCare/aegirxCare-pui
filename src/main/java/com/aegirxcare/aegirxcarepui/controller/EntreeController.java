package com.aegirxcare.aegirxcarepui.controller;

import com.aegirxcare.aegirxcarepui.dto.entree.EntreeCriteria;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeDTO;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeSearchResponse;
import com.aegirxcare.aegirxcarepui.dto.entree.LigneEntreeDTO;
import com.aegirxcare.aegirxcarepui.model.Produit;
import com.aegirxcare.aegirxcarepui.model.entree.Entree;
import com.aegirxcare.aegirxcarepui.model.entree.LigneEntree;
import com.aegirxcare.aegirxcarepui.transformer.entree.EntreeTransformer;
import com.aegirxcare.aegirxcarepui.transformer.entree.LigneEntreeTransformer;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
@Transactional(readOnly = true)
public class EntreeController {

    @PersistenceContext
    private EntityManager entityManager;

    private final EntreeTransformer entreeTransformer;
    private final LigneEntreeTransformer ligneEntreeTransformer;
    private final ProduitController produitController;

    public EntreeController(
            EntreeTransformer entreeTransformer,
            LigneEntreeTransformer ligneEntreeTransformer,
            ProduitController produitController) {
        this.entreeTransformer = entreeTransformer;
        this.ligneEntreeTransformer = ligneEntreeTransformer;
        this.produitController = produitController;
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

        List<LigneEntreeDTO> lignesDto = dto.lignesEntree();
        if (lignesDto == null || lignesDto.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les lignes d'entrée sont obligatoires.");
        }

        for (int i = 0; i < lignesDto.size(); i++) {
            LigneEntreeDTO ligneDto = lignesDto.get(i);
            int numeroLigne = ligneDto.numeroLigne() != null ? ligneDto.numeroLigne() : i + 1;
            entree.addLigneEntree(buildNewLigne(ligneDto, numeroLigne));
        }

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
        applyHeaderUpdates(entree, dto);
        syncLignes(entree, dto.lignesEntree());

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
     * Synchronise les lignes d'une entrée (suppression des lignes retirées, mise à
     * jour et ajouts).
     */
    private void syncLignes(Entree entree, List<LigneEntreeDTO> lignesDto) {
        Map<Long, LigneEntree> existingById = new HashMap<>();
        for (LigneEntree existing : entree.getLignesEntree()) {
            if (existing.getId() != null) {
                existingById.put(existing.getId(), existing);
            }
        }

        Set<Long> keptIds = new HashSet<>();
        for (LigneEntreeDTO ligneDto : lignesDto) {
            if (ligneDto != null && ligneDto.id() != null) {
                keptIds.add(ligneDto.id());
            }
        }

        boolean removedAny = false;
        for (LigneEntree existing : new ArrayList<>(entree.getLignesEntree())) {
            if (existing.getId() != null && !keptIds.contains(existing.getId())) {
                entree.removeLigneEntree(existing);
                removedAny = true;
            }
        }
        if (removedAny) {
            entityManager.flush();
        }

        for (int i = 0; i < lignesDto.size(); i++) {
            LigneEntreeDTO ligneDto = lignesDto.get(i);
            if (ligneDto == null || ligneDto.quantite() == null || ligneDto.quantite() < 1) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La quantité de chaque ligne doit être au moins égale à 1.");
            }

            int numeroLigne = i + 1;
            LigneEntree existing = ligneDto.id() != null ? existingById.get(ligneDto.id()) : null;

            if (existing != null) {
                existing.setNumeroLigne(numeroLigne);
                existing.setQuantite(ligneDto.quantite());
                existing.setStockage(hasText(ligneDto.stockage()) ? ligneDto.stockage().trim() : null);
                existing.setCodeUf(hasText(ligneDto.codeUf()) ? ligneDto.codeUf().trim() : null);
            } else {
                entree.addLigneEntree(buildNewLigne(ligneDto, numeroLigne));
            }
        }
    }

    /**
     * Crée une nouvelle entité LigneEntree prête à être rattachée après résolution
     * du produit.
     */
    private LigneEntree buildNewLigne(LigneEntreeDTO ligneDto, int numeroLigne) {
        Produit produit = produitController.resolveProduitEntree(ligneDto);
        LigneEntree ligne = ligneEntreeTransformer.toEntity(ligneDto, produit);
        ligne.setId(null);
        ligne.setDeleted(false);
        ligne.setNumeroLigne(numeroLigne);
        return ligne;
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
