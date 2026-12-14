package com.shoploc.shoplocgovernanceservice.catalog;

/**
 * Accès au service catalogue (implémentation : HttpCommerceCatalogClient).
 * L'interface permet aux tests de le remplacer par un faux catalogue.
 */
public interface CommerceCatalogClient {

    /** Crée le commerce une fois une demande de validation acceptée. Retourne l'id du commerce créé. */
    Long createCommerce(String name, String address, String phone, String idCommercant);
}
