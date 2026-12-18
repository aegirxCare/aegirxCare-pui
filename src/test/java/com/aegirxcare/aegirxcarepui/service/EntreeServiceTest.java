package com.aegirxcare.aegirxcarepui.service;

import com.aegirxcare.aegirxcarepui.controller.EntreeController;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeCriteria;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeDTO;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeSearchResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntreeServiceTest {

    @Mock
    private EntreeController entreeController;

    @InjectMocks
    private EntreeService entreeService;

    private EntreeDTO sampleDto(Long id) {
        return new EntreeDTO(
            id, 1001, LocalDateTime.now(), "Sanofi Santé", "Livraison fournisseur",
            "PUI Centrale", "UF-PHARM", null, "BROUILLON", LocalDateTime.now(),
            "Dr. Haddad", false, List.of()
        );
    }

    @Test
    void getEntreeByCriteria_delegatesToController() {
        EntreeCriteria criteria = new EntreeCriteria(
            null, "Sanofi", null, null, null, null, null, null, null, null, null, 0, 20
        );
        EntreeSearchResponse expected = new EntreeSearchResponse(List.of(sampleDto(1L)), 1, 0, 20);
        when(entreeController.searchByCriteria(criteria)).thenReturn(expected);

        EntreeSearchResponse result = entreeService.getEntreeByCriteria(criteria);

        assertThat(result).isSameAs(expected);
        verify(entreeController).searchByCriteria(criteria);
    }

    @Test
    void getById_returnsOkWhenFoundAndNotFoundWhenMissing() {
        EntreeDTO dto = sampleDto(1L);
        when(entreeController.findById(1L)).thenReturn(Optional.of(dto));
        when(entreeController.findById(999L)).thenReturn(Optional.empty());

        ResponseEntity<EntreeDTO> okResponse = entreeService.getById(1L);
        ResponseEntity<EntreeDTO> missingResponse = entreeService.getById(999L);

        assertThat(okResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(okResponse.getBody()).isEqualTo(dto);
        assertThat(missingResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void create_returnsCreatedWithBody() {
        EntreeDTO input = sampleDto(null);
        EntreeDTO created = sampleDto(10L);
        when(entreeController.create(input)).thenReturn(created);

        ResponseEntity<EntreeDTO> response = entreeService.create(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(created);
    }

    @Test
    void update_returnsOkWithUpdatedBody() {
        EntreeDTO input = sampleDto(1L);
        when(entreeController.update(1L, input)).thenReturn(input);

        ResponseEntity<EntreeDTO> response = entreeService.update(1L, input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(input);
    }
}
