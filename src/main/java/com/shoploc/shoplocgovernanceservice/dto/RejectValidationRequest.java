package com.shoploc.shoplocgovernanceservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record RejectValidationRequest(
        @Schema(example = "Adresse introuvable, merci de vérifier.") @NotBlank(message = "Le motif de refus est obligatoire") String motif
) {}
