package com.aegirxcare.aegirxcarepui.service;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aegirxcare.aegirxcarepui.controller.StockController;
import com.aegirxcare.aegirxcarepui.dto.stocks.StockCriteria;
import com.aegirxcare.aegirxcarepui.dto.stocks.StockSearchResponse;

@RestController
@RequestMapping("/api/pui/stocks")
public class StockService {

    private final StockController stockController;

    public StockService(StockController stockController) {
        this.stockController = stockController;
    }

    @GetMapping({ "", "/" })
    public StockSearchResponse getStockByCriteria(@ParameterObject StockCriteria critere) {
        return stockController.searchStock(critere);
    }

    @GetMapping("/searchByMagasin")
    public StockSearchResponse searchProduitByMagasin(@RequestParam(required = false) String code) {
        return stockController.searchProduitByMagasin(code);
    }

    @GetMapping("/searchByMagasinAndCodeProduit")
    public StockSearchResponse searchProduitByMagasinAndCodeProduit(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String produit) {
        return stockController.searchProduitByMagasinAndCodeProduit(code, produit);
    }

}
