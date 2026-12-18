package com.aegirxcare.aegirxcarepui.service;

import com.aegirxcare.aegirxcarepui.controller.SortieController;
import com.aegirxcare.aegirxcarepui.dto.sortie.SortieCriteria;
import com.aegirxcare.aegirxcarepui.dto.sortie.SortieDTO;
import com.aegirxcare.aegirxcarepui.dto.sortie.SortieSearchResponse;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pui/sortie")
public class SortieService {

    private final SortieController sortieController;

    public SortieService(SortieController sortieController) {
        this.sortieController = sortieController;
    }

    @GetMapping({"", "/"})
    public SortieSearchResponse getSortieByCriteria(@ParameterObject SortieCriteria critere) {
        return sortieController.searchByCriteria(critere);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SortieDTO> getById(@PathVariable Long id){
        return sortieController.findById(id)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

