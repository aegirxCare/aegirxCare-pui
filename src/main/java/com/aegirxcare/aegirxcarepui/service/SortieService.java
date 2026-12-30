package com.aegirxcare.aegirxcarepui.service;

import com.aegirxcare.aegirxcarepui.controller.SortieController;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeDTO;
import com.aegirxcare.aegirxcarepui.dto.sortie.SortieCriteria;
import com.aegirxcare.aegirxcarepui.dto.sortie.SortieDTO;
import com.aegirxcare.aegirxcarepui.dto.sortie.SortieSearchResponse;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/nouveau")
    public ResponseEntity<SortieDTO> create(@RequestBody SortieDTO sortie){
        SortieDTO created = sortieController.create(sortie);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SortieDTO> update(@PathVariable Long id, @RequestBody SortieDTO sortie){
        SortieDTO updated = sortieController.update(id, sortie);
        return ResponseEntity.ok(updated);
    }
}

