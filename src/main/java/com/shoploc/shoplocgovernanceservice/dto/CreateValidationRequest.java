package com.shoploc.shoplocgovernanceservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CreateValidationRequest(
        @Schema(example = "Le Pain Doré") @NotBlank(message = "Le nom du commerce est obligatoire") String nomCommerce,
        @Schema(example = "12 rue du Marché") @NotBlank(message = "L'adresse est obligatoire") String adresseCommerce,
        @Schema(example = "0601020304", nullable = true) String telephoneCommerce
) {}
