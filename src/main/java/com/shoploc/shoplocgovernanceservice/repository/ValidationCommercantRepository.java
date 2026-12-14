package com.shoploc.shoplocgovernanceservice.repository;

import com.shoploc.shoplocgovernanceservice.entity.StatutValidation;
import com.shoploc.shoplocgovernanceservice.entity.ValidationCommercant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ValidationCommercantRepository extends JpaRepository<ValidationCommercant, Long> {
    List<ValidationCommercant> findByStatut(StatutValidation statut);

    List<ValidationCommercant> findByIdCommercant(String idCommercant);

    Optional<ValidationCommercant> findFirstByIdCommercantOrderByDateDemandeDesc(String idCommercant);
}
