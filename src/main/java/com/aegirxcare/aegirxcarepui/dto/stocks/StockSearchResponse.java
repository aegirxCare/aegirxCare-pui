package com.aegirxcare.aegirxcarepui.dto.stocks;

import java.util.List;

public record StockSearchResponse(
    List<StockDTO> items,
    long total,
    int offset,
    int limit
) {}
