package com.aegirxcare.aegirxcarepui.controller;

import com.aegirxcare.aegirxcarepui.dto.entree.LigneEntreeDTO;
import com.aegirxcare.aegirxcarepui.model.Produit;
import com.aegirxcare.aegirxcarepui.model.entree.Entree;
import com.aegirxcare.aegirxcarepui.model.entree.LigneEntree;
import com.aegirxcare.aegirxcarepui.transformer.entree.LigneEntreeTransformer;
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
public class LigneEntreeController {

    @PersistenceContext
    private EntityManager entityManager;

    private final LigneEntreeTransformer ligneEntreeTransformer;
    private final ProduitController produitController;
    private final StockController stockController;

    public LigneEntreeController(
            LigneEntreeTransformer ligneEntreeTransformer,
            ProduitController produitController,
            StockController stockController) {
        this.ligneEntreeTransformer = ligneEntreeTransformer;
        this.produitController = produitController;
        this.stockController = stockController;
    }

    /**
     * Attache les nouvelles lignes à une entrée lors de sa création et incrémente le stock associé.
     */
    @Transactional
    public void addLignesOnCreate(Entree entree, List<LigneEntreeDTO> lignesDto) {
        if (lignesDto == null || lignesDto.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les lignes d'entrée sont obligatoires.");
        }

        for (int i = 0; i < lignesDto.size(); i++) {
            LigneEntreeDTO ligneDto = lignesDto.get(i);
            int numeroLigne = ligneDto.numeroLigne() != null ? ligneDto.numeroLigne() : i + 1;
            LigneEntree ligne = buildNewLigne(ligneDto, numeroLigne);
            entree.addLigneEntree(ligne);

            String magasin = resolveMagasin(ligne.getStockage(), entree.getMagasin());
            stockController.updateStock(magasin, ligne.getProduit().getCodeUcd(), ligne.getQuantite(), true);
        }
    }

    /**
     * Synchronise les lignes d'une entrée lors d'une mise à jour (suppressions, modifications, ajouts)
     * et applique les deltas correspondants sur le stock.
     */
    @Transactional
    public void syncLignesOnUpdate(Entree entree, String previousHeaderMagasin, List<LigneEntreeDTO> lignesDto) {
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

        // 1. Lignes supprimées : on retire du stock ce qui avait été ajouté
        boolean removedAny = false;
        for (LigneEntree existing : new ArrayList<>(entree.getLignesEntree())) {
            if (existing.getId() != null && !keptIds.contains(existing.getId())) {
                String oldMagasin = resolveMagasin(existing.getStockage(), previousHeaderMagasin);
                stockController.updateStock(
                        oldMagasin, existing.getProduit().getCodeUcd(), existing.getQuantite(), false);
                entree.removeLigneEntree(existing);
                removedAny = true;
            }
        }
        if (removedAny) {
            entityManager.flush();
        }

        // 2. Lignes modifiées ou ajoutées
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
                String oldMagasin = resolveMagasin(existing.getStockage(), previousHeaderMagasin);
                int oldQuantite = existing.getQuantite() != null ? existing.getQuantite() : 0;

                String newStockage = hasText(ligneDto.stockage()) ? ligneDto.stockage().trim() : null;
                String newMagasin = resolveMagasin(newStockage, entree.getMagasin());
                int newQuantite = ligneDto.quantite();
                String codeUcd = existing.getProduit().getCodeUcd();

                applyStockDeltaForEntree(oldMagasin, oldQuantite, newMagasin, newQuantite, codeUcd);

                existing.setNumeroLigne(numeroLigne);
                existing.setQuantite(newQuantite);
                existing.setStockage(newStockage);
                existing.setCodeUf(hasText(ligneDto.codeUf()) ? ligneDto.codeUf().trim() : null);
            } else {
                LigneEntree newLigne = buildNewLigne(ligneDto, numeroLigne);
                entree.addLigneEntree(newLigne);

                String newMagasin = resolveMagasin(newLigne.getStockage(), entree.getMagasin());
                stockController.updateStock(
                        newMagasin, newLigne.getProduit().getCodeUcd(), newLigne.getQuantite(), true);
            }
        }
    }

    private void applyStockDeltaForEntree(
            String oldMagasin, int oldQuantite,
            String newMagasin, int newQuantite,
            String codeUcd) {
        if (!Objects.equals(oldMagasin, newMagasin)) {
            if (oldQuantite > 0) {
                stockController.updateStock(oldMagasin, codeUcd, oldQuantite, false);
            }
            stockController.updateStock(newMagasin, codeUcd, newQuantite, true);
            return;
        }

        int delta = newQuantite - oldQuantite;
        if (delta > 0) {
            stockController.updateStock(newMagasin, codeUcd, delta, true);
        } else if (delta < 0) {
            stockController.updateStock(newMagasin, codeUcd, -delta, false);
        }
    }

    private LigneEntree buildNewLigne(LigneEntreeDTO ligneDto, int numeroLigne) {
        Produit produit = produitController.resolveProduitEntree(ligneDto);
        LigneEntree ligne = ligneEntreeTransformer.toEntity(ligneDto, produit);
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
