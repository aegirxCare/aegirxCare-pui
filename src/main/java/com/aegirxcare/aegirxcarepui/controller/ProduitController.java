package com.aegirxcare.aegirxcarepui.controller;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aegirxcare.aegirxcarepui.dto.LigneEntreeDTO;
import com.aegirxcare.aegirxcarepui.model.Produit;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Component
@Transactional(readOnly = true)
public class ProduitController {

    @PersistenceContext
    private EntityManager entityManager;

    public ProduitController() {
    }

    public Produit resolveProduit(LigneEntreeDTO ligneDto) {
        if (ligneDto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une ligne d'entrée est invalide.");
        }

        if (ligneDto.getProduitId() != null) {
            StringBuilder hql = new StringBuilder();
            hql.append("SELECT p FROM Produit p ");
            hql.append("WHERE p.id = :id AND p.deleted = false");

            List<Produit> produits = entityManager.createQuery(hql.toString(), Produit.class)
                    .setParameter("id", ligneDto.getProduitId())
                    .getResultList();

            if (!produits.isEmpty()) {
                return produits.getFirst();
            }
        }

        if (hasText(ligneDto.getProduitCodeUcd())) {
            StringBuilder hql = new StringBuilder();
            hql.append("SELECT p FROM Produit p ");
            hql.append("WHERE LOWER(p.codeUcd) = :codeUcd AND p.deleted = false");

            List<Produit> produits = entityManager.createQuery(hql.toString(), Produit.class)
                    .setParameter("codeUcd", ligneDto.getProduitCodeUcd().trim().toLowerCase(Locale.ROOT))
                    .getResultList();

            if (!produits.isEmpty()) {
                return produits.getFirst();
            }
        }

        if (hasText(ligneDto.getProduitDci())) {
            StringBuilder hql = new StringBuilder();
            hql.append("SELECT p FROM Produit p ");
            hql.append("WHERE (LOWER(p.dci) LIKE :search OR LOWER(p.libelleTallman) LIKE :search) ");
            hql.append("AND p.deleted = false");

            List<Produit> produits = entityManager.createQuery(hql.toString(), Produit.class)
                    .setParameter("search", toLikePattern(ligneDto.getProduitDci()))
                    .setMaxResults(1)
                    .getResultList();

            if (!produits.isEmpty()) {
                return produits.getFirst();
            }

            // Fallback insensible aux accents (ex. "paracetamol" -> "Paracétamol")
            String normalizedSearch = normalizeText(ligneDto.getProduitDci());
            List<Produit> allProduits = entityManager.createQuery(
                    "SELECT p FROM Produit p WHERE p.deleted = false",
                    Produit.class).getResultList();

            for (Produit p : allProduits) {
                if (normalizeText(p.getDci()).contains(normalizedSearch)
                        || normalizeText(p.getLibelleTallman()).contains(normalizedSearch)) {
                    return p;
                }
            }
        }

        String label = hasText(ligneDto.getProduitDci())
                ? ligneDto.getProduitDci()
                : String.valueOf(ligneDto.getProduitCodeUcd());
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Produit introuvable en base : « " + label + " ».");
    }

    private static String normalizeText(String value) {
        if (value == null) {
            return "";
        }
        String normalized = Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "");
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String toLikePattern(String value) {
        return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }
}
