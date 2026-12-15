package com.aegirxcare.aegirxcarepui.repository;

import com.aegirxcare.aegirxcarepui.dto.EntreeCriteria;
import com.aegirxcare.aegirxcarepui.dto.EntreeSearchResponse;

public interface EntreeRepositoryCustom {

    EntreeSearchResponse searchByCriteria(EntreeCriteria criteria);
}
