package com.aegirxcare.aegirxcarepui.transformer;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.aegirxcare.aegirxcarepui.controller.CommunController;
import com.aegirxcare.aegirxcarepui.dto.CodeLibelleDTO;
import com.aegirxcare.aegirxcarepui.dto.stocks.StockDTO;
import com.aegirxcare.aegirxcarepui.model.Stock;

@Component
public class StockTransformer {

    public List<StockDTO> toDtoList(
            List<Stock> entities,
            Map<String, String> magasinsByCode,
            Map<String, String> produitsByCode) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        return entities.stream()
                .map(e -> new StockDTO(
                        e.getId(),
                        e.getQuantite(),
                        toCodeLibelle(e.getNumeroMagasin(), magasinsByCode),
                        toCodeLibelle(e.getCodeUCD(), produitsByCode)))
                .toList();
    }

    private CodeLibelleDTO toCodeLibelle(String code, Map<String, String> libellesByCode) {
        if (code == null) {
            return null;
        }
        return new CodeLibelleDTO(code, libellesByCode.getOrDefault(code, code));
    }
}
