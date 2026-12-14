package com.shoploc.shoplocgovernanceservice.dto;

import com.shoploc.shoplocgovernanceservice.entity.StatutValidation;
import com.shoploc.shoplocgovernanceservice.entity.ValidationCommercant;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Une demande de validation de commerçant.")
public record ValidationResponse(
        Long id,
        String idCommercant,
        String nomCommerce,
        String adresseCommerce,
        String telephoneCommerce,
        StatutValidation statut,
        Instant dateDemande,
        Instant dateDecision,
        String motifRefus
) {
    public static ValidationResponse fromEntity(ValidationCommercant v) {
        return new ValidationResponse(
                v.getId(), v.getIdCommercant(), v.getNomCommerce(), v.getAdresseCommerce(),
                v.getTelephoneCommerce(), v.getStatut(), v.getDateDemande(), v.getDateDecision(), v.getMotifRefus());
    }
}
