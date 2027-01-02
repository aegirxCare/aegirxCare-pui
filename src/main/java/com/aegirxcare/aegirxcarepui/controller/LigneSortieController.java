package com.aegirxcare.aegirxcarepui.controller;

import com.aegirxcare.aegirxcarepui.dto.sortie.LigneSortieDTO;
import com.aegirxcare.aegirxcarepui.model.Produit;
import com.aegirxcare.aegirxcarepui.model.sortie.LigneSortie;
import com.aegirxcare.aegirxcarepui.model.sortie.Sortie;
import com.aegirxcare.aegirxcarepui.transformer.sortie.LigneSortieTransformer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Component
@Transactional(readOnly = true)
public class LigneSortieController {

    @PersistenceContext
    private EntityManager entityManager;

    private final LigneSortieTransformer ligneSortieTransformer;
    private final ProduitController produitController;
    private final StockController stockController;

    public LigneSortieController(
            LigneSortieTransformer ligneSortieTransformer,
            ProduitController produitController,
            StockController stockController) {
        this.ligneSortieTransformer = ligneSortieTransformer;
        this.produitController = produitController;
        this.stockController = stockController;
    }

    /**
     * Attache les nouvelles lignes à une sortie lors de sa création et décrémente le stock associé.
     */
    @Transactional
    public void addLignesOnCreate(Sortie sortie, List<LigneSortieDTO> lignesDto) {
        if (lignesDto == null || lignesDto.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les lignes de sortie sont obligatoires.");
        }

        for (int i = 0; i < lignesDto.size(); i++) {
            LigneSortieDTO ligneDto = lignesDto.get(i);
            int numeroLigne = ligneDto.numeroLigne() != null ? ligneDto.numeroLigne() : i + 1;
            LigneSortie ligne = buildNewLigne(ligneDto, numeroLigne);
            sortie.addLigneSortie(ligne);

            String magasin = resolveMagasin(ligne.getStockage(), sortie.getMagasin());
            stockController.updateStock(magasin, ligne.getProduit().getCodeUcd(), ligne.getQuantite(), false);
        }
    }

    /**
     * Synchronise les lignes d'une sortie lors d'une mise à jour (suppressions, modifications, ajouts)
     * et applique les deltas correspondants sur le stock.
     */
    @Transactional
    public void syncLignesOnUpdate(Sortie sortie, String previousHeaderMagasin, List<LigneSortieDTO> lignesDto) {
        Map<Long, LigneSortie> existingById = new HashMap<>();
        for (LigneSortie existing : sortie.getLignesSortie()) {
            if (existing.getId() != null) {
                existingById.put(existing.getId(), existing);
            }
        }

        Set<Long> keptIds = new HashSet<>();
        for (LigneSortieDTO ligneDto : lignesDto) {
            if (ligneDto != null && ligneDto.id() != null) {
                keptIds.add(ligneDto.id());
            }
        }

        // 1. Lignes supprimées : on restitue au stock ce qui avait été sorti
        boolean removedAny = false;
        for (LigneSortie existing : new ArrayList<>(sortie.getLignesSortie())) {
            if (existing.getId() != null && !keptIds.contains(existing.getId())) {
                String oldMagasin = resolveMagasin(existing.getStockage(), previousHeaderMagasin);
                stockController.updateStock(
                        oldMagasin, existing.getProduit().getCodeUcd(), existing.getQuantite(), true);
                sortie.removeLigneSortie(existing);
                removedAny = true;
            }
        }
        if (removedAny) {
            entityManager.flush();
        }

        // 2. Lignes modifiées ou ajoutées
        for (int i = 0; i < lignesDto.size(); i++) {
            LigneSortieDTO ligneDto = lignesDto.get(i);
            if (ligneDto == null || ligneDto.quantite() == null || ligneDto.quantite() < 1) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La quantité de chaque ligne doit être au moins égale à 1.");
            }

            int numeroLigne = i + 1;
            LigneSortie existing = ligneDto.id() != null ? existingById.get(ligneDto.id()) : null;

            if (existing != null) {
                String oldMagasin = resolveMagasin(existing.getStockage(), previousHeaderMagasin);
                int oldQuantite = existing.getQuantite() != null ? existing.getQuantite() : 0;

                String newStockage = hasText(ligneDto.stockage()) ? ligneDto.stockage().trim() : null;
                String newMagasin = resolveMagasin(newStockage, sortie.getMagasin());
                int newQuantite = ligneDto.quantite();
                String codeUcd = existing.getProduit().getCodeUcd();

                applyStockDeltaForSortie(oldMagasin, oldQuantite, newMagasin, newQuantite, codeUcd);

                existing.setNumeroLigne(numeroLigne);
                existing.setQuantite(newQuantite);
                existing.setStockage(newStockage);
                existing.setCodeUf(hasText(ligneDto.codeUf()) ? ligneDto.codeUf().trim() : null);
            } else {
                LigneSortie newLigne = buildNewLigne(ligneDto, numeroLigne);
                sortie.addLigneSortie(newLigne);

                String newMagasin = resolveMagasin(newLigne.getStockage(), sortie.getMagasin());
                stockController.updateStock(
                        newMagasin, newLigne.getProduit().getCodeUcd(), newLigne.getQuantite(), false);
            }
        }
    }

    private void applyStockDeltaForSortie(
            String oldMagasin, int oldQuantite,
            String newMagasin, int newQuantite,
            String codeUcd) {
        if (!Objects.equals(oldMagasin, newMagasin)) {
            if (oldQuantite > 0) {
                stockController.updateStock(oldMagasin, codeUcd, oldQuantite, true);
            }
            stockController.updateStock(newMagasin, codeUcd, newQuantite, false);
            return;
        }

        int delta = newQuantite - oldQuantite;
        if (delta > 0) {
            stockController.updateStock(newMagasin, codeUcd, delta, false);
        } else if (delta < 0) {
            stockController.updateStock(newMagasin, codeUcd, -delta, true);
        }
    }

    private LigneSortie buildNewLigne(LigneSortieDTO ligneDto, int numeroLigne) {
        Produit produit = produitController.resolveProduitSortie(ligneDto);
        LigneSortie ligne = ligneSortieTransformer.toEntity(ligneDto, produit);
        ligne.setId(null);
        ligne.setDeleted(false);
        ligne.setNumeroLigne(numeroLigne);
        return ligne;
    }

    private static String resolveMagasin(String ligneStockage, String headerMagasin) {
        if (hasText(ligneStockage)) {
            return ligneStockage.trim();
        }
        return hasText(headerMagasin) ? headerMagasin.trim() : null;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
