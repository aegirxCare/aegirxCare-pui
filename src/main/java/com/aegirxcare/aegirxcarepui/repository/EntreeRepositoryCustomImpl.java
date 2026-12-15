package com.aegirxcare.aegirxcarepui.repository;

import com.aegirxcare.aegirxcarepui.dto.EntreeCriteria;
import com.aegirxcare.aegirxcarepui.dto.EntreeSearchResponse;
import com.aegirxcare.aegirxcarepui.models.Entree;
import com.aegirxcare.aegirxcarepui.models.LigneEntree;
import com.aegirxcare.aegirxcarepui.models.Produit;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EntreeRepositoryCustomImpl implements EntreeRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public EntreeSearchResponse searchByCriteria(EntreeCriteria criteria) {
        EntreeCriteria safeCriteria = criteria != null
            ? criteria
            : new EntreeCriteria(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);

        int offset = safeCriteria.safeOffset();
        int limit = safeCriteria.safeLimit();

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // 1. Requête paginée (LIMIT / OFFSET)
        CriteriaQuery<Entree> dataQuery = cb.createQuery(Entree.class);
        Root<Entree> root = dataQuery.from(Entree.class);
        List<Predicate> dataPredicates = buildPredicates(cb, dataQuery, root, safeCriteria);
        dataQuery.select(root)
            .where(dataPredicates.toArray(Predicate[]::new))
            .orderBy(cb.desc(root.get("dateEntree")), cb.desc(root.get("id")));

        List<Entree> items = entityManager.createQuery(dataQuery)
            .setFirstResult(offset)
            .setMaxResults(limit)
            .getResultList();

        // 2. Requête COUNT(*) avec les mêmes filtres
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Entree> countRoot = countQuery.from(Entree.class);
        List<Predicate> countPredicates = buildPredicates(cb, countQuery, countRoot, safeCriteria);
        countQuery.select(cb.count(countRoot))
            .where(countPredicates.toArray(Predicate[]::new));

        long total = entityManager.createQuery(countQuery).getSingleResult();

        return new EntreeSearchResponse(items, total, offset, limit);
    }

    private List<Predicate> buildPredicates(
        CriteriaBuilder cb,
        CriteriaQuery<?> query,
        Root<Entree> root,
        EntreeCriteria c
    ) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.isFalse(root.get("deleted")));

        if (c.numeroEntree() != null) {
            predicates.add(cb.equal(root.get("numeroEntree"), c.numeroEntree()));
        }
        if (hasText(c.numeroCommande())) {
            predicates.add(likeIgnoreCase(cb, root.get("numeroCommande"), c.numeroCommande()));
        }
        if (hasText(c.numeroBl())) {
            predicates.add(likeIgnoreCase(cb, root.get("numeroBl"), c.numeroBl()));
        }
        if (hasText(c.fournisseur())) {
            predicates.add(likeIgnoreCase(cb, root.get("fournisseur"), c.fournisseur()));
        }
        if (hasText(c.magasin())) {
            predicates.add(likeIgnoreCase(cb, root.get("magasin"), c.magasin()));
        }
        if (hasText(c.uf())) {
            predicates.add(likeIgnoreCase(cb, root.get("uf"), c.uf()));
        }
        if (hasText(c.motif())) {
            predicates.add(likeIgnoreCase(cb, root.get("motif"), c.motif()));
        }
        if (hasText(c.statut())) {
            predicates.add(cb.equal(cb.upper(root.get("statut")), c.statut().trim().toUpperCase(Locale.ROOT)));
        }
        if (c.dateDebut() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("dateEntree"), c.dateDebut().atStartOfDay()));
        }
        if (c.dateFin() != null) {
            predicates.add(cb.lessThan(root.get("dateEntree"), c.dateFin().plusDays(1).atStartOfDay()));
        }
        if (hasText(c.utilisateur())) {
            predicates.add(likeIgnoreCase(cb, root.get("createdBy"), c.utilisateur()));
        }

        // Sous-requête EXISTS sur ligne_entree / produit si un critère produit/lot/stupéfiant est fourni
        boolean filterOnLines = hasText(c.numeroLot()) || hasText(c.produit()) || c.estStupefiant() != null;
        if (filterOnLines) {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<LigneEntree> ligneRoot = subquery.from(LigneEntree.class);

            List<Predicate> subPredicates = new ArrayList<>();
            subPredicates.add(cb.equal(ligneRoot.get("entree"), root));
            subPredicates.add(cb.isFalse(ligneRoot.get("deleted")));

            if (hasText(c.numeroLot())) {
                subPredicates.add(likeIgnoreCase(cb, ligneRoot.get("numeroLot"), c.numeroLot()));
            }

            if (hasText(c.produit()) || c.estStupefiant() != null) {
                Join<LigneEntree, Produit> produitJoin = ligneRoot.join("produit", JoinType.INNER);
                subPredicates.add(cb.isFalse(produitJoin.get("deleted")));

                if (hasText(c.produit())) {
                    String pattern = toLikePattern(c.produit());
                    subPredicates.add(cb.or(
                        cb.like(cb.lower(produitJoin.get("dci")), pattern),
                        cb.like(cb.lower(produitJoin.get("libelleTallman")), pattern),
                        cb.like(cb.lower(produitJoin.get("codeUcd")), pattern)
                    ));
                }
                if (c.estStupefiant() != null) {
                    subPredicates.add(cb.equal(produitJoin.get("estStupefiant"), c.estStupefiant()));
                }
            }

            subquery.select(cb.literal(1L)).where(subPredicates.toArray(Predicate[]::new));
            predicates.add(cb.exists(subquery));
        }

        return predicates;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static Predicate likeIgnoreCase(CriteriaBuilder cb, Path<String> path, String value) {
        return cb.like(cb.lower(path), toLikePattern(value));
    }

    private static String toLikePattern(String value) {
        return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }
}
