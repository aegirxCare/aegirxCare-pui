package com.aegirxcare.aegirxcarepui.service;

import java.util.List;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aegirxcare.aegirxcarepui.controller.CommunController;
import com.aegirxcare.aegirxcarepui.dto.CodeLibelleDTO;

@RestController
@RequestMapping("/api/pui/commun")
public class CommunService {

    private final CommunController communController;

    public CommunService(CommunController communController) {
        this.communController = communController;
    }

    @GetMapping("/magasin")
    public List<CodeLibelleDTO> getMagasin(@RequestParam(required = false) String params) {
        return communController.searchMagasin(params);
    }

    @GetMapping("/fournisseur")
    public List<CodeLibelleDTO> getFounisseur(@RequestParam(required = false) String params) {
        return communController.searchFournisseur(params);
    }
}
