package com.aegirxcare.aegirxcarepui.controller;

import com.aegirxcare.aegirxcarepui.dto.stocks.StockCriteria;
import com.aegirxcare.aegirxcarepui.dto.stocks.StockSearchResponse;
import com.aegirxcare.aegirxcarepui.model.Magasin;
import com.aegirxcare.aegirxcarepui.model.Mouvement;
import com.aegirxcare.aegirxcarepui.model.Produit;
import com.aegirxcare.aegirxcarepui.model.Stock;
import com.aegirxcare.aegirxcarepui.transformer.StockTransformer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Transactional(readOnly = true)
public class StockController {

    @PersistenceContext
    private EntityManager entityManager;

    private final StockTransformer stockTransformer;

    public StockController(StockTransformer stockTransformer) {
        this.stockTransformer = stockTransformer;
    }

    public StockSearchResponse searchStock(StockCriteria criteria) {
        StockCriteria safeCriteria = criteria != null
                ? criteria
                : new StockCriteria(null, null, null, null);

        int offset = safeCriteria.safeOffset();
        int limit = safeCriteria.safeLimit();

        Map<String, Object> params = new HashMap<>();
        String whereClause = buildWhereClause(safeCriteria, params);

        StringBuilder dataHql = new StringBuilder();
        dataHql.append("SELECT s FROM Stock s ");
        dataHql.append(whereClause);
        dataHql.append(" ORDER BY s.id DESC");

        TypedQuery<Stock> dataQuery = entityManager.createQuery(dataHql.toString(), Stock.class);
        applyParameters(dataQuery, params);
        dataQuery.setFirstResult(offset);
        dataQuery.setMaxResults(limit);
        List<Stock> items = dataQuery.getResultList();

        StringBuilder countHql = new StringBuilder();
        countHql.append("SELECT COUNT(s) FROM Stock s ");
        countHql.append(whereClause);

        TypedQuery<Long> countQuery = entityManager.createQuery(countHql.toString(), Long.class);
        applyParameters(countQuery, params);
        long total = countQuery.getSingleResult();

        Set<String> codesMagasins = items.stream()
                .map(Stock::getNumeroMagasin)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<String> codesUcd = items.stream()
                .map(Stock::getCodeUCD)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, String> magasinsByCode = codesMagasins.isEmpty()
                ? Collections.emptyMap()
                : entityManager.createQuery(
                "SELECT m FROM Magasin m WHERE m.numeroMagasin IN :codes", Magasin.class)
                  .setParameter("codes", codesMagasins)
                  .getResultList()
                  .stream()
                  .collect(Collectors.toMap(Magasin::getNumeroMagasin, Magasin::getLibelleMagasin));

        Map<String, String> produitsByCode = codesUcd.isEmpty()
                ? Collections.emptyMap()
                : entityManager.createQuery(
                "SELECT p FROM Produit p WHERE p.codeUcd IN :codes", Produit.class)
                  .setParameter("codes", codesUcd)
                  .getResultList()
                  .stream()
                  .collect(Collectors.toMap(Produit::getCodeUcd, Produit::getLibelleTallman));

        return new StockSearchResponse(
                stockTransformer.toDtoList(items, magasinsByCode, produitsByCode),
                total, offset, limit);
    }

    public String buildWhereClause(StockCriteria criteria, Map<String, Object> params) {
        StringBuilder where = new StringBuilder();
        where.append("WHERE 1=1");

        if (hasText(criteria.produit())) {
            where.append(" AND (LOWER(s.codeUCD) LIKE :produit");
            where.append(" OR EXISTS (SELECT 1 FROM Produit p WHERE p.codeUcd = s.codeUCD AND p.deleted = false");
            where.append(" AND (LOWER(p.dci) LIKE :produit OR LOWER(p.libelleTallman) LIKE :produit)))");
            params.put("produit", toLikePattern(criteria.produit()));
        }
        if (hasText(criteria.magasin())) {
            where.append(" AND (LOWER(s.numeroMagasin) LIKE :magasin");
            where.append(" OR EXISTS (SELECT 1 FROM Magasin m WHERE m.numeroMagasin = s.numeroMagasin");
            where.append(" AND LOWER(m.libelleMagasin) LIKE :magasin))");
            params.put("magasin", toLikePattern(criteria.magasin()));
        }
        return where.toString();
    }

    private void applyParameters(TypedQuery<?> query, Map<String, Object> params) {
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

    public StockSearchResponse searchProduitByMagasin(String code) {
        return searchProduitByMagasinAndCodeProduit(code, null);
    }

    public StockSearchResponse searchProduitByMagasinAndCodeProduit(String code, String produit) {
        int offset = 0;
        int limit = 200;

        Map<String, Object> params = new HashMap<>();
        StringBuilder where = new StringBuilder("WHERE 1=1");

        if (hasText(code)) {
            where.append(" AND LOWER(s.numeroMagasin) = :code");
            params.put("code", code.trim().toLowerCase(Locale.ROOT));
        }
        if (hasText(produit)) {
            where.append(" AND (LOWER(s.codeUCD) LIKE :produit");
            where.append(" OR EXISTS (SELECT 1 FROM Produit p WHERE p.codeUcd = s.codeUCD AND p.deleted = false");
            where.append(" AND (LOWER(p.dci) LIKE :produit OR LOWER(p.libelleTallman) LIKE :produit)))");
            params.put("produit", toLikePattern(produit));
        }

        TypedQuery<Stock> query = entityManager.createQuery(
                "SELECT s FROM Stock s " + where + " ORDER BY s.id DESC", Stock.class);
        applyParameters(query, params);
        query.setFirstResult(offset);
        query.setMaxResults(limit);
        List<Stock> items = query.getResultList();

        TypedQuery<Long> countQuery = entityManager.createQuery(
                "SELECT COUNT(s) FROM Stock s " + where, Long.class);
        applyParameters(countQuery, params);
        long total = countQuery.getSingleResult();

        return buildSearchResponse(items, total, offset, limit);
    }

    private StockSearchResponse buildSearchResponse(List<Stock> items, long total, int offset, int limit) {
        Set<String> codesMagasins = items.stream()
                .map(Stock::getNumeroMagasin)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<String> codesUcd = items.stream()
                .map(Stock::getCodeUCD)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, String> magasinsByCode = codesMagasins.isEmpty()
                ? Collections.emptyMap()
                : entityManager.createQuery(
                "SELECT m FROM Magasin m WHERE m.numeroMagasin IN :codes", Magasin.class)
                  .setParameter("codes", codesMagasins)
                  .getResultList()
                  .stream()
                  .collect(Collectors.toMap(Magasin::getNumeroMagasin, Magasin::getLibelleMagasin));

        Map<String, String> produitsByCode = codesUcd.isEmpty()
                ? Collections.emptyMap()
                : entityManager.createQuery(
                "SELECT p FROM Produit p WHERE p.codeUcd IN :codes", Produit.class)
                  .setParameter("codes", codesUcd)
                  .getResultList()
                  .stream()
                  .collect(Collectors.toMap(Produit::getCodeUcd, Produit::getLibelleTallman));

        return new StockSearchResponse(
                stockTransformer.toDtoList(items, magasinsByCode, produitsByCode),
                total, offset, limit);
    }

    @Transactional
    public void updateStock(String magasin, String codeProduit, Integer quantite, boolean isEntree) {
        if (!hasText(codeProduit) || quantite == null || quantite <= 0) {
            return;
        }

        Optional<String> resolvedMagasin = resolveNumeroMagasin(magasin);
        if (resolvedMagasin.isEmpty()) {
            return;
        }

        String numeroMagasin = resolvedMagasin.get();
        String codeUcd = codeProduit.trim();

        List<Stock> found = entityManager.createQuery(
                "SELECT s FROM Stock s WHERE s.numeroMagasin = :magasin AND s.codeUCD = :codeProduit",
                Stock.class)
                .setParameter("magasin", numeroMagasin)
                .setParameter("codeProduit", codeUcd)
                .setMaxResults(1)
                .getResultList();

        if (isEntree) {
            if (found.isEmpty()) {
                Stock newStock = new Stock();
                newStock.setNumeroMagasin(numeroMagasin);
                newStock.setCodeUCD(codeUcd);
                newStock.setQuantite(quantite);
                entityManager.persist(newStock);
            } else {
                Stock stock = found.getFirst();
                stock.setQuantite(stock.getQuantite() + quantite);
            }
        } else {
            int disponible = found.isEmpty() ? 0 : found.getFirst().getQuantite();
            if (disponible < quantite) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Stock insuffisant pour le produit " + codeUcd + " dans le magasin " + numeroMagasin
                                + " (disponible : " + disponible + ", demandé : " + quantite + ").");
            }
            Stock stock = found.getFirst();
            stock.setQuantite(disponible - quantite);
        }

        Mouvement mouvement = new Mouvement();
        mouvement.setNumeroMagasin(numeroMagasin);
        mouvement.setCodeUCD(codeUcd);
        mouvement.setQuantite(quantite);
        mouvement.setSigne(!isEntree); // FALSE = entrée (+), TRUE = sortie (-)
        mouvement.setCreatedAt(LocalDateTime.now());
        entityManager.persist(mouvement);
    }

    private Optional<String> resolveNumeroMagasin(String magasin) {
        if (!hasText(magasin)) {
            return Optional.empty();
        }
        String normalized = magasin.trim().toLowerCase(Locale.ROOT);
        List<String> results = entityManager.createQuery(
                "SELECT m.numeroMagasin FROM Magasin m WHERE LOWER(m.numeroMagasin) = :val OR LOWER(m.libelleMagasin) = :val",
                String.class)
                .setParameter("val", normalized)
                .setMaxResults(1)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    }
}
