package com.aegirxcare.aegirxcarepui.controller.entreeController;

import com.aegirxcare.aegirxcarepui.dto.EntreeCriteria;
import com.aegirxcare.aegirxcarepui.dto.EntreeSearchResponse;
import com.aegirxcare.aegirxcarepui.models.Entree;
import com.aegirxcare.aegirxcarepui.service.EntreeService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pui/entree")
public class EntreeController {

    private final EntreeService entreeService;

    public EntreeController(EntreeService entreeService) {
        this.entreeService = entreeService;
    }

    @GetMapping({"", "/"})
    public EntreeSearchResponse getEntreeByCriteria(@ParameterObject EntreeCriteria critere) {
        return entreeService.search(critere);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Entree> getById(@PathVariable Long id) {
        return entreeService.findById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
