package com.aegirxcare.aegirxcarepui.service;

import com.aegirxcare.aegirxcarepui.controller.EntreeController;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeCriteria;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeDTO;
import com.aegirxcare.aegirxcarepui.dto.entree.EntreeSearchResponse;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pui/entree")
public class EntreeService {

    private final EntreeController entreeController;

    public EntreeService(EntreeController entreeController) {
        this.entreeController = entreeController;
    }

    @GetMapping({"", "/"})
    public EntreeSearchResponse getEntreeByCriteria(@ParameterObject EntreeCriteria critere) {
        return entreeController.searchByCriteria(critere);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntreeDTO> getById(@PathVariable Long id) {
        return entreeController.findById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/nouveau")
    public ResponseEntity<EntreeDTO> create(@RequestBody EntreeDTO entree) {
        EntreeDTO created = entreeController.create(entree);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntreeDTO> update(@PathVariable Long id, @RequestBody EntreeDTO entree) {
        EntreeDTO updated = entreeController.update(id, entree);
        return ResponseEntity.ok(updated);
    }
}

