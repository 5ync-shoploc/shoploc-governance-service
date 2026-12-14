package com.shoploc.shoplocgovernanceservice.controller;

import com.shoploc.shoplocgovernanceservice.dto.CreateValidationRequest;
import com.shoploc.shoplocgovernanceservice.dto.RejectValidationRequest;
import com.shoploc.shoplocgovernanceservice.entity.StatutValidation;
import com.shoploc.shoplocgovernanceservice.entity.ValidationCommercant;
import com.shoploc.shoplocgovernanceservice.service.ValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.springframework.web.server.ResponseStatusException;

class ValidationControllerTest {

    private ValidationService service;
    private ValidationController controller;

    @BeforeEach
    void setUp() {
        service = mock(ValidationService.class);
        controller = new ValidationController(service);
    }

    private static ValidationCommercant entity() {
        return ValidationCommercant.builder()
                .id(1L).idCommercant("user-1").nomCommerce("Le Pain Doré")
                .adresseCommerce("12 rue du Marché").statut(StatutValidation.EN_ATTENTE).build();
    }

    @Test
    void createValidationShouldRequireCommercantRole() {
        var ex = assertThrows(ResponseStatusException.class,
                () -> controller.createValidation("user-1", "CLIENT", new CreateValidationRequest("n", "a", null)));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void createValidationShouldDelegateToService() {
        var request = new CreateValidationRequest("Le Pain Doré", "12 rue du Marché", null);
        when(service.createValidation("user-1", request)).thenReturn(entity());

        var response = controller.createValidation("user-1", "COMMERCANT", request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void getPendingValidationsShouldRequireCollectiviteRole() {
        var ex = assertThrows(ResponseStatusException.class,
                () -> controller.getPendingValidations("user-1", "COMMERCANT"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void getPendingValidationsShouldDelegateToService() {
        when(service.getPendingValidations()).thenReturn(List.of(entity()));

        assertEquals(1, controller.getPendingValidations("collectivite-1", "COLLECTIVITE").size());
    }

    @Test
    void approveShouldRequireCollectiviteRole() {
        var ex = assertThrows(ResponseStatusException.class, () -> controller.approve(1L, "user-1", "COMMERCANT"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void approveShouldDelegateToService() {
        when(service.approve(1L, "collectivite-1")).thenReturn(entity());

        assertNotNull(controller.approve(1L, "collectivite-1", "COLLECTIVITE"));
        verify(service).approve(1L, "collectivite-1");
    }

    @Test
    void rejectShouldDelegateToServiceWithReason() {
        when(service.reject(1L, "collectivite-1", "Motif")).thenReturn(entity());

        controller.reject(1L, "collectivite-1", "COLLECTIVITE", new RejectValidationRequest("Motif"));

        verify(service).reject(1L, "collectivite-1", "Motif");
    }

    @Test
    void getMyValidationShouldDelegateToService() {
        when(service.getMyLastValidation("user-1")).thenReturn(entity());

        assertNotNull(controller.getMyValidation("user-1", "COMMERCANT"));
    }
}
