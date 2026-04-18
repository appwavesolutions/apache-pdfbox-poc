package com.apachepdfbox.poc.cerfa;

import java.io.IOException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDButton;
import org.apache.pdfbox.pdmodel.interactive.form.PDCheckBox;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;
import org.apache.pdfbox.pdmodel.interactive.form.PDTextField;

/**
 * Remplissage ciblé du Cerfa 15497*03 dont les noms de champs correspondent au fichier
 * {@code cerfa_15497-03.pdf} (liste obtenue via {@code listCerfaFields}).
 */
public final class CerfaOfficial15497Filler {

    private static final String[] FREQUENCE_CASES = {
        "Case_HCFC_2",
        "Case_HFC_5",
        "Case_Sans_12m",
        "Case_Avec_24m",
        "Case_HCFC_30",
        "Case_HFC_50",
        "Case_Sans_6m",
        "Case_Avec_12m",
        "Case_HCFC_300",
        "Case_HFC_500",
        "Case_Sans_3m",
        "Case_Avec_6m"
    };

    private static final String[] NATURE_CASES = {
        "Case_Assemblage",
        "Case_MiseService",
        "Case_Modif",
        "Case_Maintenance",
        "Case_CtrlPerio",
        "Case_CtrlNonPerio",
        "Case_Demantel",
        "Case_Autre"
    };

    private static final String[] ADR_CASES = {
        "Case_12_UN1078",
        "Case_12_Autre140601",
        "Case_12_UN3161",
        "Case_12_Autre160504"
    };

    private CerfaOfficial15497Filler() {}

    public static boolean isOfficial15497Form(PDAcroForm acro) {
        return acro != null && acro.getField("Fiche_no") != null;
    }

    public static void fill(PDDocument doc, CerfaFicheData d) throws IOException {
        PDAcroForm acro = doc.getDocumentCatalog().getAcroForm();
        if (!isOfficial15497Form(acro)) {
            throw new IllegalStateException("PDF attendu : champs officiels (ex. Fiche_no) introuvables.");
        }
        acro.setNeedAppearances(true);

        setText(acro, "Fiche_no", d.ficheNum());
        setText(acro, "Operateur", d.operateurRaisonSocialeAdresseSiret());
        setText(acro, "Detenteur", d.detenteurNomAdresseSiret());
        setText(acro, "Attestation_no", d.numeroAttestationCapacite());
        setText(acro, "Equipement_ID", d.equipementIdentification());
        setText(acro, "Equipement_Fluide", d.fluideDenomination());
        setText(acro, "Equipement_Charge", d.chargeTotaleKg());
        setText(acro, "Equipement_teqCO2", blankToEmpty(d.tonnageEquivalentCo2()));

        applyNatureIntervention(acro, d.natureInterventionLibelle());

        setText(acro, "Detecteur_ID", d.detecteurIdentification());
        applyControleDate(acro, d.detecteurControleDate());

        applySystemePermanent(acro, d.systemeDetectionPermanentOuiNon());
        applyFrequence(acro, d.frequenceControleLibelle());

        applyFuites(acro, d);
        applyQuantitesSection11(acro, d);
        applyAdr(acro, d.adrDenominationLibelle());

        setText(acro, "13_Instal", d.destinationFluideRecupere());
        setText(acro, "14_Observations", blankToEmpty(d.observations()));

        setText(acro, "Sign_Operateur_Nom", d.operateurSignataireNom());
        setText(acro, "Sign_Operateur_Qualite", d.operateurSignataireQualite());
        setText(acro, "Sign_Operateur_Date", d.operateurSignataireDateSignature());
        setText(acro, "Sign_Detenteur_Nom", d.detenteurSignataireNom());
        setText(acro, "Sign_Detenteur_Qualite", d.detenteurSignataireQualite());
        setText(acro, "Sign_Detenteur_Date", d.detenteurSignataireDateSignature());
    }

    private static String blankToEmpty(String s) {
        return s == null || s.isBlank() ? "" : s;
    }

    private static void setText(PDAcroForm acro, String name, String value) throws IOException {
        PDField f = acro.getField(name);
        if (f instanceof PDTextField tf) {
            tf.setValue(value == null ? "" : value);
        }
    }

    private static void applyNatureIntervention(PDAcroForm acro, String libelle) throws IOException {
        for (String c : NATURE_CASES) {
            uncheck(acro, c);
        }
        setText(acro, "Autre", "");

        if (libelle == null || libelle.isBlank()) {
            return;
        }
        String l = libelle.toLowerCase(Locale.ROOT);
        if (l.contains("assemblage")) {
            check(acro, "Case_Assemblage");
        }
        if (l.contains("mise") && l.contains("service")) {
            check(acro, "Case_MiseService");
        }
        if (l.contains("modification")) {
            check(acro, "Case_Modif");
        }
        if (l.contains("maintenance")) {
            check(acro, "Case_Maintenance");
        }
        if (l.contains("contrôle") || l.contains("controle")) {
            if (l.contains("non") && (l.contains("péri") || l.contains("peri"))) {
                check(acro, "Case_CtrlNonPerio");
            } else if (l.contains("péri") || l.contains("peri")) {
                check(acro, "Case_CtrlPerio");
            }
        }
        if (l.contains("démant") || l.contains("demant")) {
            check(acro, "Case_Demantel");
        }
        if (l.contains("autre") && !l.contains("maintenance")) {
            check(acro, "Case_Autre");
            setText(acro, "Autre", libelle);
        }
    }

    private static void applyControleDate(PDAcroForm acro, String raw) throws IOException {
        if (raw == null || raw.isBlank()) {
            setText(acro, "Controle_Jour", "");
            setText(acro, "Controle_Mois", "");
            setText(acro, "Controle_Annee", "");
            return;
        }
        Matcher m = Pattern.compile("(\\d{1,2})\\s*[/\\s.-]+\\s*(\\d{1,2})\\s*[/\\s.-]+\\s*(\\d{2,4})")
                .matcher(raw);
        if (m.find()) {
            setText(acro, "Controle_Jour", m.group(1));
            setText(acro, "Controle_Mois", m.group(2));
            String y = m.group(3);
            if (y.length() == 2) {
                y = "20" + y;
            }
            setText(acro, "Controle_Annee", y);
        } else {
            setText(acro, "Controle_Jour", raw);
        }
    }

    private static void applySystemePermanent(PDAcroForm acro, String ouiNon) throws IOException {
        if (ouiNon == null || ouiNon.isBlank()) {
            return;
        }
        boolean oui = ouiNon.trim().equalsIgnoreCase("oui")
                || ouiNon.trim().equalsIgnoreCase("yes")
                || ouiNon.trim().equalsIgnoreCase("o");
        PDField f = acro.getField("Bouton_Oui");
        if (f instanceof PDButton btn && btn.isRadioButton()) {
            String chosen = null;
            String fallback = null;
            for (String on : btn.getOnValues()) {
                if ("Off".equalsIgnoreCase(on)) {
                    continue;
                }
                if (fallback == null) {
                    fallback = on;
                }
                String ol = on.toLowerCase(Locale.ROOT);
                if (oui && (ol.contains("oui") || "yes".equals(ol) || "1".equals(on))) {
                    chosen = on;
                    break;
                }
                if (!oui && (ol.contains("non") || "no".equals(ol) || "0".equals(on))) {
                    chosen = on;
                    break;
                }
            }
            if (chosen == null) {
                chosen = oui ? fallback : "Off";
            }
            if (chosen != null) {
                btn.setValue(chosen);
            }
        }
    }

    private static void applyFrequence(PDAcroForm acro, String libelle) throws IOException {
        for (String c : FREQUENCE_CASES) {
            uncheck(acro, c);
        }
        if (libelle == null || libelle.isBlank()) {
            return;
        }
        String l = libelle.toLowerCase(Locale.ROOT);
        if (l.contains("hfc") && l.contains("permanent") && (l.contains("12") || l.contains("12 mois"))) {
            check(acro, "Case_HFC_5");
            check(acro, "Case_Avec_12m");
        } else if (l.contains("12") && l.contains("mois")) {
            check(acro, "Case_Avec_12m");
        }
    }

    private static void applyFuites(PDAcroForm acro, CerfaFicheData d) throws IOException {
        String fn = d.fuitesConstateesOuiNon();
        boolean oui = fn != null
                && (fn.trim().equalsIgnoreCase("oui")
                        || fn.trim().equalsIgnoreCase("yes")
                        || fn.trim().equalsIgnoreCase("o"));
        if (oui) {
            check(acro, "Case_Fuite_Oui");
            uncheck(acro, "Case_Fuite_Non");
        } else if (fn != null && !fn.isBlank()) {
            check(acro, "Case_Fuite_Non");
            uncheck(acro, "Case_Fuite_Oui");
        }

        uncheck(acro, "Case_Rep_Fuite1_realisee");
        uncheck(acro, "Case_Rep_Fuite1_AFaire");
        uncheck(acro, "Case_Rep_Fuite2_realisee");
        uncheck(acro, "Case_Rep_Fuite2_AFaire");
        uncheck(acro, "Case_Rep_Fuite3_realisee");
        uncheck(acro, "Case_Rep_Fuite3_AFaire");

        setText(acro, "Fuite_Loca_1", blankToEmpty(d.fuiteLocalisation()));
        setText(acro, "Fuite_Loca_2", "");
        setText(acro, "Fuite_Loca_3", "");

        String rep = d.fuiteReparationLibelle();
        if (rep != null) {
            String r = rep.toLowerCase(Locale.ROOT);
            if (r.contains("réalis") || r.contains("realis")) {
                check(acro, "Case_Rep_Fuite1_realisee");
            } else if (r.contains("faire") || r.contains("à faire") || r.contains("a faire")) {
                check(acro, "Case_Rep_Fuite1_AFaire");
            }
        }
    }

    private static void applyQuantitesSection11(PDAcroForm acro, CerfaFicheData d) throws IOException {
        setText(acro, "11_QA", blankToEmpty(d.fluideViergeKg()));
        setText(acro, "11_QDE", blankToEmpty(d.fluideRecupereeTotaleKg()));
        setText(acro, "11_QD", blankToEmpty(d.fluideDestineeTraitementKg()));
        setText(acro, "11_QB", "");
        setText(acro, "11_QC", "");
        setText(acro, "11_QE", "");
        setText(acro, "11_Quantite", "");
        setText(acro, "11_Denom", blankToEmpty(d.fluideDenomination()));
        setText(acro, "11_BSFF", "");
        setText(acro, "11_Contenant_ID", "");
    }

    private static void applyAdr(PDAcroForm acro, String adrLibelle) throws IOException {
        for (String c : ADR_CASES) {
            uncheck(acro, c);
        }
        if (adrLibelle == null || adrLibelle.isBlank()) {
            return;
        }
        String l = adrLibelle.toLowerCase(Locale.ROOT);
        if (l.contains("1078") || l.contains("un1078")) {
            check(acro, "Case_12_UN1078");
        } else if (l.contains("3161") || l.contains("un3161")) {
            check(acro, "Case_12_UN3161");
        } else if (l.contains("160504") || l.contains("16 05 04")) {
            check(acro, "Case_12_Autre160504");
        } else if (l.contains("140601")
                || l.contains("14 06 01")
                || l.contains("inflamm")
                || l.contains("autre")) {
            check(acro, "Case_12_Autre140601");
        }
    }

    private static void check(PDAcroForm acro, String name) throws IOException {
        PDField f = acro.getField(name);
        if (f instanceof PDCheckBox cb) {
            cb.check();
        }
    }

    private static void uncheck(PDAcroForm acro, String name) throws IOException {
        PDField f = acro.getField(name);
        if (f instanceof PDCheckBox cb) {
            cb.unCheck();
        }
    }
}
