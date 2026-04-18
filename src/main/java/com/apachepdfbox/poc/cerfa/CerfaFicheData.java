package com.apachepdfbox.poc.cerfa;

/**
 * Données métier alignées sur la fiche d'intervention (fluides frigorigènes, type Cerfa 15497*03).
 */
public record CerfaFicheData(
        String ficheNum,
        String operateurRaisonSocialeAdresseSiret,
        String numeroAttestationCapacite,
        String detenteurNomAdresseSiret,
        String equipementIdentification,
        String fluideDenomination,
        String chargeTotaleKg,
        String tonnageEquivalentCo2,
        String natureInterventionLibelle,
        String detecteurIdentification,
        String detecteurControleDate,
        String systemeDetectionPermanentOuiNon,
        String frequenceControleLibelle,
        String fuitesConstateesOuiNon,
        String fuiteLocalisation,
        String fuiteReparationLibelle,
        String fluideViergeKg,
        String fluideRecupereeTotaleKg,
        String fluideDestineeTraitementKg,
        String adrDenominationLibelle,
        String destinationFluideRecupere,
        String observations,
        String operateurSignataireNom,
        String operateurSignataireQualite,
        String operateurSignataireDateSignature,
        String detenteurSignataireNom,
        String detenteurSignataireQualite,
        String detenteurSignataireDateSignature
) {}
