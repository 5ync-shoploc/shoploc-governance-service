package com.shoploc.shoplocgovernanceservice.catalog;

import com.shoploc.shoplocgovernanceservice.exception.CatalogUnavailableException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Accès au service catalogue (shoploc-catalog-service).
 * Endpoint interne, appelé directement (sans passer par la Gateway) :
 * - POST /api/commerces/internal -> 201 commerce créé
 */
public class HttpCommerceCatalogClient implements CommerceCatalogClient {

    private final RestClient restClient;

    public HttpCommerceCatalogClient(RestClient.Builder builder, String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    /** Corps de POST /api/commerces/internal. */
    public record CreateCommerceRequest(String name, String address, String phone, String idCommercant) {}

    /** Réponse de POST /api/commerces/internal. */
    public record CommerceCreated(Long id, String name, String address) {}

    @Override
    public Long createCommerce(String name, String address, String phone, String idCommercant) {
        try {
            CommerceCreated created = restClient.post()
                    .uri("/api/commerces/internal")
                    .body(new CreateCommerceRequest(name, address, phone, idCommercant))
                    .retrieve()
                    .body(CommerceCreated.class);
            return created != null ? created.id() : null;
        } catch (RestClientException e) {
            throw new CatalogUnavailableException("Catalog service unavailable: " + e.getMessage(), e);
        }
    }
}
