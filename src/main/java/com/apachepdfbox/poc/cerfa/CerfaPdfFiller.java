package com.apachepdfbox.poc.cerfa;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;

public final class CerfaPdfFiller {

    private CerfaPdfFiller() {}

    /**
     * Détecte le type de formulaire et applique le remplissage adapté (Cerfa 15497*03 officiel, modèle
     * démo interne, ou mapping générique).
     */
    public static void fillAuto(PDDocument doc, CerfaFicheData d) throws IOException {
        PDAcroForm acro = doc.getDocumentCatalog().getAcroForm();
        if (acro == null) {
            throw new IllegalStateException("Ce PDF ne contient pas de formulaire AcroForm.");
        }
        if (CerfaOfficial15497Filler.isOfficial15497Form(acro)) {
            CerfaOfficial15497Filler.fill(doc, d);
        } else if (acro.getField("operateurBloc") != null) {
            fillDemoTemplate(doc, d);
        } else {
            fillExternalBestEffort(doc, d);
        }
    }

    public static void fillDemoTemplate(PDDocument doc, CerfaFicheData d) throws IOException {
        PDAcroForm acro = doc.getDocumentCatalog().getAcroForm();
        if (acro == null) {
            throw new IllegalStateException("Ce PDF ne contient pas de formulaire AcroForm.");
        }
        Map<String, String> values = new LinkedHashMap<>();
        values.put("ficheNum", d.ficheNum());
        values.put("operateurBloc", d.operateurRaisonSocialeAdresseSiret());
        values.put("attestationNum", d.numeroAttestationCapacite());
        values.put("detenteurBloc", d.detenteurNomAdresseSiret());
        values.put("equipementId", d.equipementIdentification());
        values.put("fluide", d.fluideDenomination());
        values.put("chargeKg", d.chargeTotaleKg());
        values.put("tco2", d.tonnageEquivalentCo2());
        values.put("natureIntervention", d.natureInterventionLibelle());
        values.put("detecteurId", d.detecteurIdentification());
        values.put("detecteurDate", d.detecteurControleDate());
        values.put("sysPermanent", d.systemeDetectionPermanentOuiNon());
        values.put("freqControle", d.frequenceControleLibelle());
        values.put("fuitesOuiNon", d.fuitesConstateesOuiNon());
        values.put("fuiteLoc", d.fuiteLocalisation());
        values.put("fuiteRepar", d.fuiteReparationLibelle());
        values.put("fluideVierge", d.fluideViergeKg());
        values.put("fluideRecupTot", d.fluideRecupereeTotaleKg());
        values.put("fluideTraitement", d.fluideDestineeTraitementKg());
        values.put("adrLibelle", d.adrDenominationLibelle());
        values.put("destination", d.destinationFluideRecupere());
        values.put("observations", d.observations());
        values.put("signOpNom", d.operateurSignataireNom());
        values.put("signOpQualite", d.operateurSignataireQualite());
        values.put("signOpDate", d.operateurSignataireDateSignature());
        values.put("signDetNom", d.detenteurSignataireNom());
        values.put("signDetQualite", d.detenteurSignataireQualite());
        values.put("signDetDate", d.detenteurSignataireDateSignature());

        acro.setNeedAppearances(true);
        for (Map.Entry<String, String> e : values.entrySet()) {
            PDField field = acro.getField(e.getKey());
            if (field != null) {
                field.setValue(e.getValue() == null ? "" : e.getValue());
            }
        }
    }

    /**
     * Remplit un PDF externe (Cerfa officiel ou autre) en essayant plusieurs noms de champs possibles
     * pour chaque donnée logique.
     */
    public static void fillExternalBestEffort(PDDocument doc, CerfaFicheData d) throws IOException {
        PDAcroForm acro = doc.getDocumentCatalog().getAcroForm();
        if (acro == null) {
            throw new IllegalStateException(
                    "Le PDF fourni n'a pas de couche AcroForm. Utilisez le PDF éditable du Cerfa ou le modele demo.");
        }
        acro.setNeedAppearances(true);
        setAny(acro, d.ficheNum(), "ficheNum", "fiche_no", "Fiche_num", "Text1");
        setAny(acro, d.operateurRaisonSocialeAdresseSiret(), "operateurBloc", "operateur", "Operateur");
        setAny(acro, d.numeroAttestationCapacite(), "attestationNum", "attestation", "num_attestation");
        setAny(acro, d.detenteurNomAdresseSiret(), "detenteurBloc", "detenteur", "Detenteur");
        setAny(acro, d.equipementIdentification(), "equipementId", "equipement", "identification");
        setAny(acro, d.fluideDenomination(), "fluide", "Fluide", "fluide_frigorigene");
        setAny(acro, d.chargeTotaleKg(), "chargeKg", "charge", "charge_totale");
        setAny(acro, d.tonnageEquivalentCo2(), "tco2", "TEQ", "tonnage");
        setAny(acro, d.natureInterventionLibelle(), "natureIntervention", "nature", "intervention");
        setAny(acro, d.detecteurIdentification(), "detecteurId", "detecteur", "num_detecteur");
        setAny(acro, d.detecteurControleDate(), "detecteurDate", "date_controle", "date_detecteur");
        setAny(acro, d.systemeDetectionPermanentOuiNon(), "sysPermanent", "systeme_permanent", "detection_permanente");
        setAny(acro, d.frequenceControleLibelle(), "freqControle", "frequence", "periodicite");
        setAny(acro, d.fuitesConstateesOuiNon(), "fuitesOuiNon", "fuites", "fuite");
        setAny(acro, d.fuiteLocalisation(), "fuiteLoc", "localisation_fuite", "loc_fuite");
        setAny(acro, d.fuiteReparationLibelle(), "fuiteRepar", "reparation_fuite", "reparation");
        setAny(acro, d.fluideViergeKg(), "fluideVierge", "fluide_vierge", "A");
        setAny(acro, d.fluideRecupereeTotaleKg(), "fluideRecupTot", "recupere", "total_recup");
        setAny(acro, d.fluideDestineeTraitementKg(), "fluideTraitement", "traitement", "D");
        setAny(acro, d.adrDenominationLibelle(), "adrLibelle", "adr", "ADR");
        setAny(acro, d.destinationFluideRecupere(), "destination", "dest", "installation_destination");
        setAny(acro, d.observations(), "observations", "obs", "Observations");
        setAny(acro, d.operateurSignataireNom(), "signOpNom", "sign_op", "nom_operateur");
        setAny(acro, d.operateurSignataireQualite(), "signOpQualite", "qualite_operateur");
        setAny(acro, d.operateurSignataireDateSignature(), "signOpDate", "date_operateur");
        setAny(acro, d.detenteurSignataireNom(), "signDetNom", "sign_det", "nom_detenteur");
        setAny(acro, d.detenteurSignataireQualite(), "signDetQualite", "qualite_detenteur");
        setAny(acro, d.detenteurSignataireDateSignature(), "signDetDate", "date_detenteur");
    }

    private static void setAny(PDAcroForm acro, String value, String... candidateNames) throws IOException {
        String v = value == null ? "" : value;
        for (String name : candidateNames) {
            PDField field = acro.getField(name);
            if (field != null) {
                field.setValue(v);
                return;
            }
        }
    }
}
