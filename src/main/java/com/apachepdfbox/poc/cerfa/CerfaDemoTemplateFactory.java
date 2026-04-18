package com.apachepdfbox.poc.cerfa;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts.FontName;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDTextField;

/**
 * Génère un PDF modèle avec champs AcroForm nommés (POC). Pour le Cerfa officiel, fournissez le PDF
 * vierge et mappez les noms de champs réels (voir {@link CerfaPdfFiller} et la tâche listCerfaFields).
 */
public final class CerfaDemoTemplateFactory {

    private static final float PAGE_H = PDRectangle.A4.getHeight();

    private CerfaDemoTemplateFactory() {}

    public static PDDocument createTemplate() throws IOException {
        PDDocument doc = new PDDocument();
        PDPage page = new PDPage(PDRectangle.A4);
        doc.addPage(page);

        PDAcroForm acroForm = new PDAcroForm(doc);
        doc.getDocumentCatalog().setAcroForm(acroForm);
        acroForm.setNeedAppearances(true);

        PDFont formFont;
        try (InputStream ttf = CerfaDemoTemplateFactory.class.getResourceAsStream(
                "/org/apache/pdfbox/resources/ttf/LiberationSans-Regular.ttf")) {
            formFont = PDType0Font.load(doc, Objects.requireNonNull(ttf, "LiberationSans introuvable"), false);
        }

        PDResources formResources = new PDResources();
        acroForm.setDefaultResources(formResources);
        String fontName = formResources.add(formFont).getName();
        String defaultAppearance = "/" + fontName + " 0 Tf 0 g";

        drawStaticLayout(doc, page);

        float y = PAGE_H - 78;
        float row = 26f;
        float fh = 18f;
        float x = 158;
        float w = 412;

        addField(page, acroForm, "ficheNum", box(x, y, 72, fh), defaultAppearance, false);
        y -= row;

        addField(page, acroForm, "operateurBloc", box(x, y - 18, w, fh + 18), defaultAppearance, true);
        y -= row + 22;

        addField(page, acroForm, "attestationNum", box(x, y, w, fh), defaultAppearance, false);
        y -= row;

        addField(page, acroForm, "detenteurBloc", box(x, y - 10, w, fh + 10), defaultAppearance, true);
        y -= row + 14;

        addField(page, acroForm, "equipementId", box(x, y - 10, w, fh + 10), defaultAppearance, true);
        y -= row + 14;

        addField(page, acroForm, "fluide", box(x, y, 120, fh), defaultAppearance, false);
        addField(page, acroForm, "chargeKg", box(x + 200, y, 80, fh), defaultAppearance, false);
        addField(page, acroForm, "tco2", box(x + 320, y, w - 320, fh), defaultAppearance, false);
        y -= row;

        addField(page, acroForm, "natureIntervention", box(x, y, w, fh), defaultAppearance, false);
        y -= row;

        addField(page, acroForm, "detecteurId", box(x, y, 200, fh), defaultAppearance, false);
        addField(page, acroForm, "detecteurDate", box(x + 260, y, 160, fh), defaultAppearance, false);
        y -= row;

        addField(page, acroForm, "sysPermanent", box(x, y, 80, fh), defaultAppearance, false);
        y -= row;

        addField(page, acroForm, "freqControle", box(x, y, w, fh), defaultAppearance, true);
        y -= row;

        addField(page, acroForm, "fuitesOuiNon", box(x, y, 80, fh), defaultAppearance, false);
        y -= row - 6;

        addField(page, acroForm, "fuiteLoc", box(x, y, 200, fh), defaultAppearance, false);
        addField(page, acroForm, "fuiteRepar", box(x + 220, y, w - 220, fh), defaultAppearance, false);
        y -= row + 10;

        addField(page, acroForm, "fluideVierge", box(x, y, 90, fh), defaultAppearance, false);
        addField(page, acroForm, "fluideRecupTot", box(x + 120, y, 90, fh), defaultAppearance, false);
        addField(page, acroForm, "fluideTraitement", box(x + 240, y, 90, fh), defaultAppearance, false);
        y -= row;

        addField(page, acroForm, "adrLibelle", box(x, y, w, fh), defaultAppearance, true);
        y -= row;

        addField(page, acroForm, "destination", box(x, y - 8, w, fh + 8), defaultAppearance, true);
        y -= row + 12;

        addField(page, acroForm, "observations", box(x, y - 28, w, fh + 28), defaultAppearance, true);
        y -= row + 36;

        addField(page, acroForm, "signOpNom", box(x, y, w / 2f - 6, fh), defaultAppearance, false);
        addField(page, acroForm, "signDetNom", box(x + w / 2f + 6, y, w / 2f - 6, fh), defaultAppearance, false);
        y -= row;

        addField(page, acroForm, "signOpQualite", box(x, y, w / 2f - 6, fh), defaultAppearance, false);
        addField(page, acroForm, "signDetQualite", box(x + w / 2f + 6, y, w / 2f - 6, fh), defaultAppearance, false);
        y -= row;

        addField(page, acroForm, "signOpDate", box(x, y, w / 2f - 6, fh), defaultAppearance, false);
        addField(page, acroForm, "signDetDate", box(x + w / 2f + 6, y, w / 2f - 6, fh), defaultAppearance, false);

        return doc;
    }

    private static PDRectangle box(float x, float yTopBaseline, float width, float height) {
        float yLl = yTopBaseline - height + 3;
        return new PDRectangle(x, yLl, width, height);
    }

    private static void addField(
            PDPage page,
            PDAcroForm acroForm,
            String partialName,
            PDRectangle rect,
            String defaultAppearance,
            boolean multiline)
            throws IOException {
        PDTextField tf = new PDTextField(acroForm);
        tf.setPartialName(partialName);
        tf.setMultiline(multiline);
        tf.setDefaultAppearance(defaultAppearance);
        acroForm.getFields().add(tf);
        PDAnnotationWidget widget = tf.getWidgets().get(0);
        widget.setRectangle(rect);
        widget.setPage(page);
        page.getAnnotations().add(widget);
    }

    private static void drawStaticLayout(PDDocument doc, PDPage page) throws IOException {
        PDFont helv = new PDType1Font(FontName.HELVETICA);
        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
            cs.setNonStrokingColor(0.15f, 0.25f, 0.45f);
            cs.beginText();
            cs.setFont(helv, 16);
            cs.newLineAtOffset(48, PAGE_H - 48);
            cs.showText("FICHE D'INTERVENTION (POC)");
            cs.endText();

            cs.beginText();
            cs.setFont(helv, 9);
            cs.newLineAtOffset(48, PAGE_H - 64);
            cs.showText("Cerfa 15497*03 - champs dynamiques via Apache PDFBox (modele interne, pas le PDF officiel)");
            cs.endText();

            float y = PAGE_H - 88;
            float step = 26f;
            label(cs, helv, 48, y, "Fiche n");
            y -= step;
            label(cs, helv, 48, y, "[1] Operateur");
            y -= step + 18;
            label(cs, helv, 48, y, "N attestation capacite");
            y -= step;
            label(cs, helv, 48, y, "[2] Detenteur");
            y -= step + 12;
            label(cs, helv, 48, y, "[3] Equipement / fluide / charge / tCO2");
            y -= step;
            label(cs, helv, 48, y, "[4] Nature intervention");
            y -= step;
            label(cs, helv, 48, y, "[5] Detecteur / date controle");
            y -= step;
            label(cs, helv, 48, y, "[6] Systeme permanent detection");
            y -= step;
            label(cs, helv, 48, y, "[7-9] Frequence controle");
            y -= step;
            label(cs, helv, 48, y, "[10] Fuites / localisation / reparation");
            y -= step + 14;
            label(cs, helv, 48, y, "[11] Quantites fluide (kg)");
            y -= step;
            label(cs, helv, 48, y, "[12] ADR/RID");
            y -= step;
            label(cs, helv, 48, y, "[13] Destination fluide recupere");
            y -= step + 12;
            label(cs, helv, 48, y, "[14] Observations");
            y -= step + 40;
            label(cs, helv, 48, y, "Signatures operateur / detenteur");
        }
    }

    private static void label(PDPageContentStream cs, PDFont font, float x, float y, String text)
            throws IOException {
        cs.setNonStrokingColor(0f, 0f, 0f);
        cs.beginText();
        cs.setFont(font, 8);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }
}
