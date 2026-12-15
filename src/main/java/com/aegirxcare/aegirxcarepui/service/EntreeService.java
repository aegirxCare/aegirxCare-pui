package com.aegirxcare.aegirxcarepui.service;

import com.aegirxcare.aegirxcarepui.dto.EntreeCriteria;
import com.aegirxcare.aegirxcarepui.dto.EntreeSearchResponse;
import com.aegirxcare.aegirxcarepui.models.Entree;
import com.aegirxcare.aegirxcarepui.repository.EntreeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class EntreeService {

    private final EntreeRepository entreeRepository;

    public EntreeService(EntreeRepository entreeRepository) {
        this.entreeRepository = entreeRepository;
    }

    public EntreeSearchResponse search(EntreeCriteria criteria) {
        return entreeRepository.searchByCriteria(criteria);
    }

    public Optional<Entree> findById(Long id) {
        return entreeRepository.findByIdAndDeletedFalse(id);
    }
}
