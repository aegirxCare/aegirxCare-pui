package com.aegirxcare.aegirxcarepui.controller;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aegirxcare.aegirxcarepui.dto.entree.EntreeCriteria;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeDTO;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeSearchResponse;
import com.aegirxcare.aegirxcarepui.dto.entree.LigneEntreeDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class EntreeControllerIntegrationTest {

    @Autowired
    private EntreeController entreeController;

    @Autowired
    private EntityManager entityManager;

    @Test
    void searchByCriteria_excludesBrouillonAndAnnuleeByDefault() {
        EntreeSearchResponse response = entreeController.searchByCriteria(null);

        // V2 seed: 1001, 1002, 1003, 1004 visibles ; 1005 (BROUILLON) et 1006 (ANNULEE) exclus
        assertThat(response.total()).isEqualTo(4);
        assertThat(response.items())
            .extracting(EntreeDTO::statut)
            .doesNotContain("BROUILLON", "ANNULEE");
    }

    @Test
    void searchByCriteria_filtersOnHeaderAndProductCriteria() {
        EntreeCriteria criteria = new EntreeCriteria(
            1002, "Renaudin", "Morphine", "Coffre", "UF-STUP", "coffre",
            "RECEPTIONNEE", true, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
            "Haddad", -5, 500
        );

        EntreeSearchResponse response = entreeController.searchByCriteria(criteria);

        assertThat(response.offset()).isZero();
        assertThat(response.limit()).isEqualTo(100);
        assertThat(response.total()).isEqualTo(1);
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().getFirst().numeroEntree()).isEqualTo(1002);
    }

    @Test
    void findById_returnsEntreeWithLinesAndEmptyForUnknownOrNull() {
        Long id1001 = findEntreeIdByNumero(1001);

        Optional<EntreeDTO> found = entreeController.findById(id1001);
        assertThat(found).isPresent();
        assertThat(found.get().numeroEntree()).isEqualTo(1001);
        assertThat(found.get().lignesEntree()).hasSize(2);
        assertThat(found.get().lignesEntree().getFirst().produitCodeUcd()).isEqualTo("3400891420185");

        assertThat(entreeController.findById(null)).isEmpty();
        assertThat(entreeController.findById(999999L)).isEmpty();
    }

    @Test
    void create_persistsEntreeAndResolvesProduitsByUcdDciAndNormalizedAccent() {
        Long morphineId = findProduitIdByUcd("3400895518734");

        EntreeDTO payload = new EntreeDTO(
            null, null, LocalDateTime.of(2026, 12, 17, 14, 0),
            "Laboratoire Test", "Livraison fournisseur", "PUI Centrale", "UF-PHARM",
            "Création de test", "BROUILLON", null, "Testeur", false,
            List.of(
                new LigneEntreeDTO(null, null, null, "3400892651042", null, null, null, 15, "PUI Centrale", "UF-PHARM", false),
                new LigneEntreeDTO(null, null, null, null, "paracetamol", null, null, 20, "PUI Centrale", "UF-PHARM", false),
                new LigneEntreeDTO(null, null, morphineId, null, null, null, null, 5, "Coffre Stupéfiants", "UF-STUP", false)
            )
        );

        EntreeDTO created = entreeController.create(payload);

        assertThat(created.id()).isNotNull();
        assertThat(created.numeroEntree()).isGreaterThan(1006);
        assertThat(created.lignesEntree()).hasSize(3);
        assertThat(created.lignesEntree().get(0).produitDci()).isEqualTo("Vancomycine");
        assertThat(created.lignesEntree().get(1).produitDci()).isEqualTo("Paracétamol");
        assertThat(created.lignesEntree().get(2).produitId()).isEqualTo(morphineId);
    }

    @Test
    void create_rejectsInvalidPayloads() {
        assertThatThrownBy(() -> entreeController.create(null))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(e -> ((ResponseStatusException) e).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);

        EntreeDTO noLines = new EntreeDTO(
            null, null, null, "Sanofi", "Livraison fournisseur", "PUI Centrale", "UF-PHARM",
            null, "BROUILLON", null, null, false, List.of()
        );
        assertThatThrownBy(() -> entreeController.create(noLines))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(e -> ((ResponseStatusException) e).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);

        EntreeDTO unknownProduit = new EntreeDTO(
            null, null, null, "Sanofi", "Livraison fournisseur", "PUI Centrale", "UF-PHARM",
            null, "BROUILLON", null, null, false,
            List.of(new LigneEntreeDTO(null, 1, null, "INCONNU", "ProduitInexistant", null, null, 10, null, null, false))
        );
        assertThatThrownBy(() -> entreeController.create(unknownProduit))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(e -> ((ResponseStatusException) e).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void update_onBrouillonUpdatesHeaderModifiesAddsAndRemovesLines() {
        Long id1005 = findEntreeIdByNumero(1005);
        EntreeDTO existing = entreeController.findById(id1005).orElseThrow();
        LigneEntreeDTO firstLine = existing.lignesEntree().getFirst();

        EntreeDTO updatePayload = new EntreeDTO(
            id1005, 9999, LocalDateTime.of(2026, 12, 17, 16, 30),
            "Novo Nordisk MAJ", "Livraison fournisseur", "PUI Centrale", "UF-ENDO",
            "Validé après contrôle", "RECEPTIONNEE", null, null, false,
            List.of(
                new LigneEntreeDTO(firstLine.id(), 1, firstLine.produitId(), null, null, null, null, 40, "PUI Centrale", "UF-ENDO", false),
                new LigneEntreeDTO(null, 2, null, null, "Vancomycine", null, null, 8, "PUI Centrale", "UF-ENDO", false)
            )
        );

        EntreeDTO updated = entreeController.update(id1005, updatePayload);

        assertThat(updated.numeroEntree()).isEqualTo(1005);
        assertThat(updated.fournisseur()).isEqualTo("Novo Nordisk MAJ");
        assertThat(updated.statut()).isEqualTo("RECEPTIONNEE");
        assertThat(updated.lignesEntree()).hasSize(2);
        assertThat(updated.lignesEntree().get(0).quantite()).isEqualTo(40);
        assertThat(updated.lignesEntree().get(1).produitDci()).isEqualTo("Vancomycine");
    }

    @Test
    void update_onPartielleRemovesDeletedLinesAndRenumbersRemaining() {
        Long id1003 = findEntreeIdByNumero(1003);
        EntreeDTO existing = entreeController.findById(id1003).orElseThrow();
        LigneEntreeDTO secondLine = existing.lignesEntree().get(1);

        EntreeDTO updatePayload = new EntreeDTO(
            id1003, null, null, existing.fournisseur(), existing.motif(),
            existing.magasin(), existing.uf(), existing.commentaire(), "PARTIELLE",
            null, null, false,
            List.of(new LigneEntreeDTO(secondLine.id(), 2, secondLine.produitId(), null, null, null, null, 15, secondLine.stockage(), secondLine.codeUf(), false))
        );

        EntreeDTO updated = entreeController.update(id1003, updatePayload);

        assertThat(updated.lignesEntree()).hasSize(1);
        assertThat(updated.lignesEntree().getFirst().numeroLigne()).isEqualTo(1);
        assertThat(updated.lignesEntree().getFirst().quantite()).isEqualTo(15);
    }

    @Test
    void update_onReceptionneeOnlyUpdatesCommentaire() {
        Long id1001 = findEntreeIdByNumero(1001);
        EntreeDTO payload = new EntreeDTO(
            id1001, null, null, "Fournisseur Piraté", "Autre motif", "Autre magasin", "UF-AUTRE",
            "Nouveau commentaire autorisé", "BROUILLON", null, null, false, List.of()
        );

        EntreeDTO updated = entreeController.update(id1001, payload);

        assertThat(updated.fournisseur()).isEqualTo("Sanofi Santé");
        assertThat(updated.statut()).isEqualTo("RECEPTIONNEE");
        assertThat(updated.commentaire()).isEqualTo("Nouveau commentaire autorisé");
        assertThat(updated.lignesEntree()).hasSize(2);
    }

    @Test
    void update_rejectsAnnuleeAndNotFoundAndInvalidValues() {
        Long id1006 = findEntreeIdByNumero(1006);
        EntreeDTO dummy = new EntreeDTO(
            id1006, null, null, "Test", "Motif", null, null,
            "Note", "BROUILLON", null, null, false, List.of()
        );

        assertThatThrownBy(() -> entreeController.update(id1006, dummy))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(e -> ((ResponseStatusException) e).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThatThrownBy(() -> entreeController.update(999999L, dummy))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(e -> ((ResponseStatusException) e).getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);

        assertThatThrownBy(() -> entreeController.update(null, dummy))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(e -> ((ResponseStatusException) e).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);

        Long id1005 = findEntreeIdByNumero(1005);
        EntreeDTO invalidQty = new EntreeDTO(
            id1005, null, null, "Novo Nordisk", "Livraison fournisseur", "PUI Centrale", "UF-ENDO",
            null, "BROUILLON", null, null, false,
            List.of(new LigneEntreeDTO(null, 1, null, "3400891420185", null, null, null, 0, null, null, false))
        );
        assertThatThrownBy(() -> entreeController.update(id1005, invalidQty))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(e -> ((ResponseStatusException) e).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private Long findEntreeIdByNumero(int numeroEntree) {
        return entityManager.createQuery(
                "SELECT e.id FROM Entree e WHERE e.numeroEntree = :num", Long.class)
            .setParameter("num", numeroEntree)
            .getSingleResult();
    }

    private Long findProduitIdByUcd(String codeUcd) {
        return entityManager.createQuery(
                "SELECT p.id FROM Produit p WHERE p.codeUcd = :ucd", Long.class)
            .setParameter("ucd", codeUcd)
            .getSingleResult();
    }
}
