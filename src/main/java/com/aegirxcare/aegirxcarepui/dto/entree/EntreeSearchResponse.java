package com.aegirxcare.aegirxcarepui.dto.entree;

import java.util.List;

public record EntreeSearchResponse(
    List<EntreeDTO> items,
    long total,
    int offset,
    int limit
) {}
