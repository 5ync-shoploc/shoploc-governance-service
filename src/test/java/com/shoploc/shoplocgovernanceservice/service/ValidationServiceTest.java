package com.shoploc.shoplocgovernanceservice.service;

import com.shoploc.shoplocgovernanceservice.catalog.CommerceCatalogClient;
import com.shoploc.shoplocgovernanceservice.dto.CreateValidationRequest;
import com.shoploc.shoplocgovernanceservice.entity.StatutValidation;
import com.shoploc.shoplocgovernanceservice.entity.ValidationCommercant;
import com.shoploc.shoplocgovernanceservice.repository.ValidationCommercantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ValidationServiceTest {

    private ValidationCommercantRepository repository;
    private CommerceCatalogClient catalogClient;
    private ValidationService service;

    @BeforeEach
    void setUp() {
        repository = mock(ValidationCommercantRepository.class);
        catalogClient = mock(CommerceCatalogClient.class);
        service = new ValidationService(repository, catalogClient);
    }

    private static ValidationCommercant pending() {
        return ValidationCommercant.builder()
                .id(1L).idCommercant("user-1").nomCommerce("Le Pain Doré")
                .adresseCommerce("12 rue du Marché").statut(StatutValidation.EN_ATTENTE).build();
    }

    @Test
    void createValidationShouldSavePendingRequest() {
        when(repository.save(any(ValidationCommercant.class))).thenAnswer(i -> i.getArgument(0));

        var result = service.createValidation("user-1", new CreateValidationRequest("Le Pain Doré", "12 rue du Marché", "0601020304"));

        assertEquals(StatutValidation.EN_ATTENTE, result.getStatut());
        assertEquals("user-1", result.getIdCommercant());
    }

    @Test
    void getPendingValidationsShouldDelegateToRepository() {
        when(repository.findByStatut(StatutValidation.EN_ATTENTE)).thenReturn(List.of(pending()));

        assertEquals(1, service.getPendingValidations().size());
    }

    @Test
    void approveShouldCreateCommerceAndMarkValidated() {
        ValidationCommercant validation = pending();
        when(repository.findById(1L)).thenReturn(Optional.of(validation));
        when(catalogClient.createCommerce("Le Pain Doré", "12 rue du Marché", null, "user-1")).thenReturn(42L);
        when(repository.save(any(ValidationCommercant.class))).thenAnswer(i -> i.getArgument(0));

        var result = service.approve(1L, "validateur-1");

        assertEquals(StatutValidation.VALIDEE, result.getStatut());
        assertEquals(42L, result.getIdCommerceCree());
        assertEquals("validateur-1", result.getIdValidateur());
        assertNotNull(result.getDateDecision());
    }

    @Test
    void rejectShouldMarkRefusedWithReason() {
        when(repository.findById(1L)).thenReturn(Optional.of(pending()));
        when(repository.save(any(ValidationCommercant.class))).thenAnswer(i -> i.getArgument(0));

        var result = service.reject(1L, "validateur-1", "Adresse introuvable");

        assertEquals(StatutValidation.REFUSEE, result.getStatut());
        assertEquals("Adresse introuvable", result.getMotifRefus());
        verifyNoInteractions(catalogClient);
    }

    @Test
    void approveShouldRejectAlreadyProcessedRequest() {
        ValidationCommercant validated = pending();
        validated.setStatut(StatutValidation.VALIDEE);
        when(repository.findById(1L)).thenReturn(Optional.of(validated));

        var ex = assertThrows(ResponseStatusException.class, () -> service.approve(1L, "validateur-1"));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void approveShouldRejectUnknownRequest() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        var ex = assertThrows(ResponseStatusException.class, () -> service.approve(99L, "validateur-1"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
