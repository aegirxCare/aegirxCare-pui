package com.aegirxcare.aegirxcarepui.dto;

import com.aegirxcare.aegirxcarepui.models.Entree;

import java.util.List;

public record EntreeSearchResponse(
    List<Entree> items,
    long total,
    int offset,
    int limit
) {}
