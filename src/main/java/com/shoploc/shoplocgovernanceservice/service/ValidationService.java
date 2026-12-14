package com.shoploc.shoplocgovernanceservice.service;

import com.shoploc.shoplocgovernanceservice.catalog.CommerceCatalogClient;
import com.shoploc.shoplocgovernanceservice.dto.CreateValidationRequest;
import com.shoploc.shoplocgovernanceservice.entity.StatutValidation;
import com.shoploc.shoplocgovernanceservice.entity.ValidationCommercant;
import com.shoploc.shoplocgovernanceservice.repository.ValidationCommercantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class ValidationService {

    private final ValidationCommercantRepository repository;
    private final CommerceCatalogClient catalogClient;

    public ValidationService(ValidationCommercantRepository repository, CommerceCatalogClient catalogClient) {
        this.repository = repository;
        this.catalogClient = catalogClient;
    }

    /** Demande de validation créée automatiquement à l'inscription d'un commerçant. */
    public ValidationCommercant createValidation(String idCommercant, CreateValidationRequest request) {
        ValidationCommercant validation = ValidationCommercant.builder()
                .idCommercant(idCommercant)
                .nomCommerce(request.nomCommerce())
                .adresseCommerce(request.adresseCommerce())
                .telephoneCommerce(request.telephoneCommerce())
                .statut(StatutValidation.EN_ATTENTE)
                .build();
        return repository.save(validation);
    }

    public List<ValidationCommercant> getPendingValidations() {
        return repository.findByStatut(StatutValidation.EN_ATTENTE);
    }

    /** La dernière demande du commerçant connecté (pour qu'il voie où elle en est). */
    public ValidationCommercant getMyLastValidation(String idCommercant) {
        return repository.findFirstByIdCommercantOrderByDateDemandeDesc(idCommercant)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucune demande trouvée"));
    }

    public ValidationCommercant approve(Long id, String validatorId) {
        ValidationCommercant validation = findPending(id);

        Long commerceId = catalogClient.createCommerce(
                validation.getNomCommerce(), validation.getAdresseCommerce(),
                validation.getTelephoneCommerce(), validation.getIdCommercant());

        validation.setStatut(StatutValidation.VALIDEE);
        validation.setDateDecision(Instant.now());
        validation.setIdValidateur(validatorId);
        validation.setIdCommerceCree(commerceId);
        return repository.save(validation);
    }

    public ValidationCommercant reject(Long id, String validatorId, String motif) {
        ValidationCommercant validation = findPending(id);

        validation.setStatut(StatutValidation.REFUSEE);
        validation.setDateDecision(Instant.now());
        validation.setIdValidateur(validatorId);
        validation.setMotifRefus(motif);
        return repository.save(validation);
    }

    private ValidationCommercant findPending(Long id) {
        ValidationCommercant validation = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
        if (validation.getStatut() != StatutValidation.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette demande a déjà été traitée");
        }
        return validation;
    }
}
