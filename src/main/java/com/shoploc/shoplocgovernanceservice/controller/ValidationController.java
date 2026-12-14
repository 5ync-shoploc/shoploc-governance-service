package com.shoploc.shoplocgovernanceservice.controller;

import com.shoploc.shoplocgovernanceservice.dto.CreateValidationRequest;
import com.shoploc.shoplocgovernanceservice.dto.RejectValidationRequest;
import com.shoploc.shoplocgovernanceservice.dto.ValidationResponse;
import com.shoploc.shoplocgovernanceservice.service.ValidationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/governance/validations")
@Tag(name = "Validation commerçant", description = "Validation des comptes commerçants par la collectivité.")
public class ValidationController {

    private static final String ROLE_COLLECTIVITE = "COLLECTIVITE";
    private static final String ROLE_COMMERCANT = "COMMERCANT";

    private final ValidationService service;

    public ValidationController(ValidationService service) {
        this.service = service;
    }

    @Operation(summary = "Demander la validation de mon commerce", description = "Appelé juste après l'inscription d'un commerçant.")
    @ApiResponse(responseCode = "201", description = "Demande créée, en attente de validation")
    @PostMapping
    public ResponseEntity<ValidationResponse> createValidation(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @Valid @RequestBody CreateValidationRequest request
    ) {
        requireRole(userId, userRole, ROLE_COMMERCANT, "Seul le commerçant peut demander une validation");
        var validation = service.createValidation(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ValidationResponse.fromEntity(validation));
    }

    @Operation(summary = "Ma dernière demande", description = "Le commerçant connecté consulte l'état de sa demande.")
    @ApiResponse(responseCode = "200", description = "Dernière demande")
    @ApiResponse(responseCode = "404", description = "Aucune demande trouvée")
    @GetMapping("/me")
    public ValidationResponse getMyValidation(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) {
        requireRole(userId, userRole, ROLE_COMMERCANT, "Seul le commerçant peut consulter sa demande");
        return ValidationResponse.fromEntity(service.getMyLastValidation(userId));
    }

    @Operation(summary = "Demandes en attente", description = "Réservé à la collectivité.")
    @ApiResponse(responseCode = "200", description = "Demandes en attente")
    @GetMapping
    public List<ValidationResponse> getPendingValidations(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) {
        requireRole(userId, userRole, ROLE_COLLECTIVITE, "Seule la collectivité peut consulter les demandes");
        return service.getPendingValidations().stream().map(ValidationResponse::fromEntity).toList();
    }

    @Operation(summary = "Valider une demande", description = "Crée le commerce chez catalog-service. Réservé à la collectivité.")
    @ApiResponse(responseCode = "200", description = "Demande validée, commerce créé")
    @ApiResponse(responseCode = "404", description = "Demande introuvable")
    @ApiResponse(responseCode = "409", description = "Demande déjà traitée")
    @PutMapping("/{id}/valider")
    public ValidationResponse approve(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) {
        requireRole(userId, userRole, ROLE_COLLECTIVITE, "Seule la collectivité peut valider une demande");
        return ValidationResponse.fromEntity(service.approve(id, userId));
    }

    @Operation(summary = "Refuser une demande", description = "Réservé à la collectivité.")
    @ApiResponse(responseCode = "200", description = "Demande refusée")
    @ApiResponse(responseCode = "404", description = "Demande introuvable")
    @ApiResponse(responseCode = "409", description = "Demande déjà traitée")
    @PutMapping("/{id}/refuser")
    public ValidationResponse reject(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @Valid @RequestBody RejectValidationRequest request
    ) {
        requireRole(userId, userRole, ROLE_COLLECTIVITE, "Seule la collectivité peut refuser une demande");
        return ValidationResponse.fromEntity(service.reject(id, userId, request.motif()));
    }

    private void requireRole(String userId, String userRole, String expectedRole, String forbiddenMessage) {
        if (userId == null || userId.isBlank() || userRole == null || userRole.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentification requise");
        }
        if (!expectedRole.equalsIgnoreCase(userRole)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, forbiddenMessage);
        }
    }
}
