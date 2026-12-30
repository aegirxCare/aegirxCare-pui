package com.aegirxcare.aegirxcarepui.controller;

import com.aegirxcare.aegirxcarepui.dto.entree.LigneEntreeDTO;
import com.aegirxcare.aegirxcarepui.dto.sortie.LigneSortieDTO;
import com.aegirxcare.aegirxcarepui.model.Produit;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Component
@Transactional(readOnly = true)
public class ProduitController {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Résout un produit actif à partir de son identifiant, son code UCD ou son libellé/DCI.
     */
    public Produit resolveProduitEntree(LigneEntreeDTO ligneDto) {
        if (ligneDto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une ligne d'entrée est invalide.");
        }

        if (ligneDto.produitId() != null) {
            Optional<Produit> byId = findFirst("WHERE p.id = :param AND p.deleted = false", ligneDto.produitId());
            if (byId.isPresent()) {
                return byId.get();
            }
        }

        if (hasText(ligneDto.produitCodeUcd())) {
            String ucd = ligneDto.produitCodeUcd().trim().toLowerCase(Locale.ROOT);
            Optional<Produit> byUcd = findFirst("WHERE LOWER(p.codeUcd) = :param AND p.deleted = false", ucd);
            if (byUcd.isPresent()) {
                return byUcd.get();
            }
        }

        if (hasText(ligneDto.produitDci())) {
            String pattern = "%" + ligneDto.produitDci().trim().toLowerCase(Locale.ROOT) + "%";
            Optional<Produit> byLabel = findFirst(
                "WHERE (LOWER(p.dci) LIKE :param OR LOWER(p.libelleTallman) LIKE :param) AND p.deleted = false",
                pattern
            );
            if (byLabel.isPresent()) {
                return byLabel.get();
            }

            Optional<Produit> byNormalized = findByNormalizedLabel(ligneDto.produitDci());
            if (byNormalized.isPresent()) {
                return byNormalized.get();
            }
        }

        String label = hasText(ligneDto.produitDci())
            ? ligneDto.produitDci()
            : String.valueOf(ligneDto.produitCodeUcd());
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Produit introuvable en base : « " + label + " »."
        );
    }

    /**
     * Résout un produit actif à partir de son identifiant, son code UCD ou son libellé/DCI.
     */
    public Produit resolveProduitSortie(LigneSortieDTO ligneDto) {
        if (ligneDto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une ligne de sortie est invalide.");
        }

        if (ligneDto.produitId() != null) {
            Optional<Produit> byId = findFirst("WHERE p.id = :param AND p.deleted = false", ligneDto.produitId());
            if (byId.isPresent()) {
                return byId.get();
            }
        }

        if (hasText(ligneDto.produitCodeUcd())) {
            String ucd = ligneDto.produitCodeUcd().trim().toLowerCase(Locale.ROOT);
            Optional<Produit> byUcd = findFirst("WHERE LOWER(p.codeUcd) = :param AND p.deleted = false", ucd);
            if (byUcd.isPresent()) {
                return byUcd.get();
            }
        }

        if (hasText(ligneDto.produitDci())) {
            String pattern = "%" + ligneDto.produitDci().trim().toLowerCase(Locale.ROOT) + "%";
            Optional<Produit> byLabel = findFirst(
                    "WHERE (LOWER(p.dci) LIKE :param OR LOWER(p.libelleTallman) LIKE :param) AND p.deleted = false",
                    pattern
            );
            if (byLabel.isPresent()) {
                return byLabel.get();
            }

            Optional<Produit> byNormalized = findByNormalizedLabel(ligneDto.produitDci());
            if (byNormalized.isPresent()) {
                return byNormalized.get();
            }
        }

        String label = hasText(ligneDto.produitDci())
                ? ligneDto.produitDci()
                : String.valueOf(ligneDto.produitCodeUcd());
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Produit introuvable en base : « " + label + " »."
        );
    }

    /**
     * Exécute une requête HQL ciblant Produit avec un unique paramètre nommé et retourne le premier résultat.
     */
    private Optional<Produit> findFirst(String whereClause, Object paramValue) {
        StringBuilder hql = new StringBuilder();
        hql.append("SELECT p FROM Produit p ").append(whereClause);

        List<Produit> produits = entityManager.createQuery(hql.toString(), Produit.class)
            .setParameter("param", paramValue)
            .setMaxResults(1)
            .getResultList();

        return produits.isEmpty() ? Optional.empty() : Optional.of(produits.getFirst());
    }

    /**
     * Recherche un produit actif en ignorant les accents sur la DCI et le libellé Tallman.
     */
    private Optional<Produit> findByNormalizedLabel(String search) {
        String normalizedSearch = normalizeText(search);
        List<Produit> allProduits = entityManager.createQuery(
            "SELECT p FROM Produit p WHERE p.deleted = false",
            Produit.class
        ).getResultList();

        return allProduits.stream()
            .filter(p -> normalizeText(p.getDci()).contains(normalizedSearch)
                || normalizeText(p.getLibelleTallman()).contains(normalizedSearch))
            .findFirst();
    }

    /**
     * Normalise une chaîne en minuscules sans accents ni espaces superflus.
     */
    private static String normalizeText(String value) {
        if (value == null) {
            return "";
        }
        String normalized = Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "");
    }

    /**
     * Vérifie qu'une chaîne n'est ni nulle ni uniquement composée d'espaces.
     */
    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
