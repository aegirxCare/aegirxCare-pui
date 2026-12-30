package com.aegirxcare.aegirxcarepui.dto.sortie;

import java.util.List;

public record SortieSearchResponse(
    List<SortieDTO> items,
    long total,
    int offset,
    int limit
) {}
