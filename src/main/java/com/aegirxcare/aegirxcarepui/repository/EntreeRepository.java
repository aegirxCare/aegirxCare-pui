package com.aegirxcare.aegirxcarepui.repository;

import com.aegirxcare.aegirxcarepui.models.Entree;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EntreeRepository extends JpaRepository<Entree, Long>, EntreeRepositoryCustom {

    Optional<Entree> findByIdAndDeletedFalse(Long id);
}
