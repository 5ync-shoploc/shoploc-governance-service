package com.shoploc.shoplocgovernanceservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "validation_commercant", schema = "governance")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidationCommercant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_commercant", nullable = false, length = 64)
    private String idCommercant;

    @Column(name = "nom_commerce", nullable = false)
    private String nomCommerce;

    @Column(name = "adresse_commerce", nullable = false)
    private String adresseCommerce;

    @Column(name = "telephone_commerce")
    private String telephoneCommerce;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private StatutValidation statut = StatutValidation.EN_ATTENTE;

    @Builder.Default
    @Column(name = "date_demande", nullable = false)
    private Instant dateDemande = Instant.now();

    @Column(name = "date_decision")
    private Instant dateDecision;

    @Column(name = "id_validateur", length = 64)
    private String idValidateur;

    @Column(name = "motif_refus", length = 500)
    private String motifRefus;

    @Column(name = "id_commerce_cree")
    private Long idCommerceCree;
}
