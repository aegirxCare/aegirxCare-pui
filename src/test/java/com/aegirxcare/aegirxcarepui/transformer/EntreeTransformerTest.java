package com.aegirxcare.aegirxcarepui.transformer;

import com.aegirxcare.aegirxcarepui.dto.entree.EntreeDTO;
import com.aegirxcare.aegirxcarepui.dto.entree.LigneEntreeDTO;
import com.aegirxcare.aegirxcarepui.model.Produit;
import com.aegirxcare.aegirxcarepui.model.entree.Entree;
import com.aegirxcare.aegirxcarepui.model.entree.LigneEntree;
import com.aegirxcare.aegirxcarepui.transformer.entree.EntreeTransformer;
import com.aegirxcare.aegirxcarepui.transformer.entree.LigneEntreeTransformer;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EntreeTransformerTest {

    private final LigneEntreeTransformer ligneTransformer = new LigneEntreeTransformer();
    private final EntreeTransformer entreeTransformer = new EntreeTransformer(ligneTransformer);

    @Test
    void toDtoAndToDtoWithLignes_mapsFieldsAndFiltersDeletedLines() {
        Produit produit = new Produit();
        produit.setId(10L);
        produit.setCodeUcd("3400891420185");
        produit.setDci("Paracétamol");
        produit.setLibelleTallman("Paracétamol");
        produit.setUnite("boîtes");

        LigneEntree activeLigne = new LigneEntree();
        activeLigne.setId(1L);
        activeLigne.setNumeroLigne(1);
        activeLigne.setProduit(produit);
        activeLigne.setQuantite(25);
        activeLigne.setStockage("PUI Centrale");
        activeLigne.setCodeUf("UF-PHARM");

        LigneEntree deletedLigne = new LigneEntree();
        deletedLigne.setId(2L);
        deletedLigne.setNumeroLigne(2);
        deletedLigne.setProduit(produit);
        deletedLigne.setQuantite(5);
        deletedLigne.setDeleted(true);

        Entree entree = new Entree();
        entree.setId(100L);
        entree.setNumeroEntree(1001);
        entree.setDateEntree(LocalDateTime.of(2026, 12, 16, 10, 0));
        entree.setFournisseur("Sanofi Santé");
        entree.setMotif("Livraison fournisseur");
        entree.setMagasin("PUI Centrale");
        entree.setUf("UF-PHARM");
        entree.setCommentaire("RAS");
        entree.setStatut("RECEPTIONNEE");
        entree.setCreatedBy("Dr. Haddad");
        entree.addLigneEntree(activeLigne);
        entree.addLigneEntree(deletedLigne);

        EntreeDTO headerOnly = entreeTransformer.toDto(entree);
        assertThat(headerOnly.id()).isEqualTo(100L);
        assertThat(headerOnly.fournisseur()).isEqualTo("Sanofi Santé");
        assertThat(headerOnly.lignesEntree()).isEmpty();

        EntreeDTO withLignes = entreeTransformer.toDtoWithLignes(entree);
        assertThat(withLignes.lignesEntree()).hasSize(1);
        LigneEntreeDTO ligneDto = withLignes.lignesEntree().getFirst();
        assertThat(ligneDto.produitId()).isEqualTo(10L);
        assertThat(ligneDto.produitCodeUcd()).isEqualTo("3400891420185");
        assertThat(ligneDto.produitDci()).isEqualTo("Paracétamol");
        assertThat(ligneDto.produitUnite()).isEqualTo("boîtes");
        assertThat(ligneDto.quantite()).isEqualTo(25);
    }

    @Test
    void toEntityAndNullInputs_behaveSafely() {
        assertThat(entreeTransformer.toDto(null)).isNull();
        assertThat(entreeTransformer.toDtoWithLignes(null)).isNull();
        assertThat(entreeTransformer.toEntity(null)).isNull();
        assertThat(entreeTransformer.toDtoList(null)).isEmpty();
        assertThat(entreeTransformer.toDtoList(List.of())).isEmpty();

        assertThat(ligneTransformer.toDto(null)).isNull();
        assertThat(ligneTransformer.toEntity(null, null)).isNull();
        assertThat(ligneTransformer.toDtoList(null)).isEmpty();

        EntreeDTO dto = new EntreeDTO(
            null, 1010, LocalDateTime.of(2026, 12, 17, 9, 0),
            "Aguettant", "Livraison fournisseur", "PUI Centrale", "UF-REA",
            "Note", "PARTIELLE", null, "M. Perez", false, List.of()
        );
        Entree entity = entreeTransformer.toEntity(dto);
        assertThat(entity.getNumeroEntree()).isEqualTo(1010);
        assertThat(entity.getFournisseur()).isEqualTo("Aguettant");
        assertThat(entity.getStatut()).isEqualTo("PARTIELLE");

        LigneEntreeDTO ligneDto = new LigneEntreeDTO(
            null, 1, 10L, null, null, null, null, 12, "PUI Centrale", "UF-REA", false
        );
        Produit produit = new Produit();
        produit.setId(10L);
        LigneEntree ligne = ligneTransformer.toEntity(ligneDto, produit);
        assertThat(ligne.getQuantite()).isEqualTo(12);
        assertThat(ligne.getProduit()).isSameAs(produit);
    }
}
