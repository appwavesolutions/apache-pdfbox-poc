package com.apachepdfbox.poc.invoice;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

/**
 * Génère une facture PDF « from scratch » via {@link PDPageContentStream} (pas de modèle AcroForm).
 */
public final class InvoicePdfGenerator {

    private static final float PAGE_W = PDRectangle.A4.getWidth();
    private static final float PAGE_H = PDRectangle.A4.getHeight();
    private static final float MARGIN = 40f;
    private static final float ROW_H = 13f;
    private static final float TABLE_LEFT = 40f;
    private static final float TABLE_RIGHT = PAGE_W - MARGIN;
    private static final float COL_DESC = TABLE_LEFT;
    private static final float COL_QTT = 268f;
    private static final float COL_UNIT = 328f;
    private static final float COL_DISC = 388f;
    private static final float COL_TAX = 448f;
    private static final float COL_TOTAL = 555f;
    /** Lignes de tableau ne descendent pas sous cette ordonnée (pied de page). */
    private static final float MIN_ROW_BASELINE_Y = 78f;
    /** Réserve verticale pour la ligne « Subtotal » sur la dernière page. */
    private static final float SUBTOTAL_BLOCK_RESERVE = 32f;

    private InvoicePdfGenerator() {}

    public static void generate(InvoiceData data, Path outputPath) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDFont font = loadFont(doc);
            BigDecimal subtotal = data.lines().stream()
                    .map(InvoiceLine::lineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            List<List<InvoiceLine>> pages = chunkLinesByAvailableHeight(data);
            int pageCount = pages.size();

            for (int p = 0; p < pageCount; p++) {
                boolean first = p == 0;
                boolean last = p == pageCount - 1;
                PDPage page = new PDPage(PDRectangle.A4);
                doc.addPage(page);
                try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                    float y = PAGE_H - MARGIN;
                    if (first) {
                        y = drawTopBanner(cs, font, data.topGrayBanner(), y);
                        y = drawTwoColumns(cs, font, data.client(), data.issuer(), y);
                        y = drawInvoiceTitle(cs, font, data, y);
                        y -= 8f;
                        y = drawMeta(cs, font, data, y);
                        y -= 14f;
                    } else {
                        y = PAGE_H - MARGIN - 10f;
                        drawContinuedLabel(cs, font, data.invoiceNumberLabel(), y);
                        y -= 22f;
                    }
                    y = drawTableHeader(cs, font, y);
                    for (InvoiceLine line : pages.get(p)) {
                        drawTableRow(cs, font, line, y);
                        y -= ROW_H;
                    }
                    if (last) {
                        drawSubtotal(cs, font, subtotal, y);
                    }
                    drawFooter(cs, font, data.footerLeft(), p + 1, pageCount);
                }
            }
            java.nio.file.Files.createDirectories(outputPath.getParent());
            doc.save(outputPath.toFile());
        }
    }

    /**
     * Découpe les lignes par page : on remplit l’espace vertical disponible avant de passer à la page
     * suivante (plus de quota fixe « 12 puis 34 »).
     */
    private static List<List<InvoiceLine>> chunkLinesByAvailableHeight(InvoiceData data) {
        List<InvoiceLine> all = data.lines();
        List<List<InvoiceLine>> chunks = new ArrayList<>();
        if (all.isEmpty()) {
            chunks.add(new ArrayList<>());
            return chunks;
        }
        int i = 0;
        boolean firstPage = true;
        while (i < all.size()) {
            float yBody =
                    firstPage ? yAfterTableHeaderFirstPage(data) : yAfterTableHeaderContinuationPage();
            List<InvoiceLine> pageLines = new ArrayList<>();
            while (i < all.size()) {
                int remainingAfterThis = all.size() - i - 1;
                float verticalNeed =
                        ROW_H + (remainingAfterThis == 0 ? SUBTOTAL_BLOCK_RESERVE : 0f);
                if (yBody - verticalNeed < MIN_ROW_BASELINE_Y) {
                    break;
                }
                pageLines.add(all.get(i));
                i++;
                yBody -= ROW_H;
            }
            if (pageLines.isEmpty()) {
                // Garde-fou : au moins une ligne par page pour éviter une boucle infinie
                pageLines.add(all.get(i));
                i++;
            }
            chunks.add(pageLines);
            firstPage = false;
        }
        return chunks;
    }

    /** Ordonnée (baseline première ligne du corps du tableau) après en-tête complet page 1. */
    private static float yAfterTableHeaderFirstPage(InvoiceData data) {
        float y = PAGE_H - MARGIN;
        y = yAfterTopBanner();
        y = yAfterTwoColumns(data.client(), data.issuer(), y);
        y = yAfterInvoiceTitle(y);
        y -= 8f;
        y = yAfterMeta(data, y);
        y -= 14f;
        return yAfterTableHeaderLayout(y);
    }

    private static float yAfterTableHeaderContinuationPage() {
        float y = PAGE_H - MARGIN - 10f;
        y -= 22f;
        return yAfterTableHeaderLayout(y);
    }

    private static float yAfterTopBanner() {
        float barH = 20f;
        return PAGE_H - barH - 10f;
    }

    private static float yAfterTwoColumns(InvoiceParty client, InvoiceParty issuer, float y) {
        float yL = y;
        float yR = y;
        if (client.name() != null && !client.name().isBlank()) {
            yL -= 14f;
        }
        if (issuer.name() != null && !issuer.name().isBlank()) {
            yR -= 14f;
        }
        for (int k = 0; k < client.addressLines().size(); k++) {
            yL -= 11f;
        }
        for (int k = 0; k < issuer.addressLines().size(); k++) {
            yR -= 11f;
        }
        y = Math.min(yL, yR) - 2f;
        y -= 16f;
        return y;
    }

    private static float yAfterInvoiceTitle(float y) {
        return y - 22f;
    }

    /** Même décalage vertical que {@link #drawMeta} (dernière baseline = date). */
    private static float yAfterMeta(InvoiceData data, float y) {
        y -= 12f;
        y -= 12f;
        return y;
    }

    private static float yAfterTableHeaderLayout(float y) {
        float headerH = 16f;
        float baseY = y - headerH + 3f;
        return baseY - 4f;
    }

    private static PDFont loadFont(PDDocument doc) throws IOException {
        try (InputStream ttf = InvoicePdfGenerator.class.getResourceAsStream(
                "/org/apache/pdfbox/resources/ttf/LiberationSans-Regular.ttf")) {
            return PDType0Font.load(doc, Objects.requireNonNull(ttf), false);
        }
    }

    private static float drawTopBanner(PDPageContentStream cs, PDFont font, String text, float yTop)
            throws IOException {
        float barH = 20f;
        cs.setNonStrokingColor(0.82f, 0.82f, 0.82f);
        cs.addRect(0, PAGE_H - barH, PAGE_W, barH);
        cs.fill();
        cs.setNonStrokingColor(0.38f, 0.38f, 0.38f);
        drawText(cs, font, 8.5f, MARGIN, PAGE_H - 13f, text);
        return PAGE_H - barH - 10f;
    }

    private static float drawTwoColumns(
            PDPageContentStream cs, PDFont font, InvoiceParty client, InvoiceParty issuer, float y)
            throws IOException {
        float colGap = 18f;
        float colW = (PAGE_W - 2 * MARGIN - colGap) / 2f;
        float xLeft = MARGIN;
        float xRight = MARGIN + colW + colGap;

        float yL = y;
        float yR = y;
        if (client.name() != null && !client.name().isBlank()) {
            drawText(cs, font, 10f, xLeft, yL, client.name());
            yL -= 14f;
        }
        if (issuer.name() != null && !issuer.name().isBlank()) {
            drawText(cs, font, 10f, xRight, yR, issuer.name());
            yR -= 14f;
        }
        for (String line : client.addressLines()) {
            drawText(cs, font, 8f, xLeft, yL, line);
            yL -= 11f;
        }
        for (String line : issuer.addressLines()) {
            drawText(cs, font, 8f, xRight, yR, line);
            yR -= 11f;
        }
        y = Math.min(yL, yR) - 2f;
        drawText(cs, font, 8f, xLeft, y, client.nifLine());
        drawText(cs, font, 8f, xRight, y, issuer.nifLine());
        return y - 16f;
    }

    private static float drawInvoiceTitle(PDPageContentStream cs, PDFont font, InvoiceData data, float y)
            throws IOException {
        String title = data.invoiceNumberLabel();
        float size = 12f;
        float w = textWidth(font, size, title);
        float x = (PAGE_W - w) / 2f;
        drawText(cs, font, size, x, y, title);
        cs.setStrokingColor(0f, 0f, 0f);
        cs.setLineWidth(0.6f);
        float uy = y - 2f;
        cs.moveTo(x, uy);
        cs.lineTo(x + w, uy);
        cs.stroke();

        float sw = textWidth(font, 8.5f, data.statusLabel());
        drawText(cs, font, 8.5f, PAGE_W - MARGIN - sw, y - 2f, data.statusLabel());
        return y - 22f;
    }

    private static float drawMeta(PDPageContentStream cs, PDFont font, InvoiceData data, float y)
            throws IOException {
        if (data.descriptionNote() != null && !data.descriptionNote().isBlank()) {
            drawText(cs, font, 8.5f, MARGIN, y, "Description: " + data.descriptionNote());
            y -= 12f;
        } else {
            drawText(cs, font, 8.5f, MARGIN, y, "Description:");
            y -= 12f;
        }
        drawText(cs, font, 8.5f, MARGIN, y, data.reference());
        y -= 12f;
        drawText(cs, font, 8.5f, MARGIN, y, data.dateLabel());
        return y;
    }

    private static void drawContinuedLabel(PDPageContentStream cs, PDFont font, String invLabel, float y)
            throws IOException {
        drawText(cs, font, 9f, MARGIN, y, invLabel + " (continuação)");
    }

    private static float drawTableHeader(PDPageContentStream cs, PDFont font, float y) throws IOException {
        float headerH = 16f;
        float baseY = y - headerH + 3f;
        cs.setNonStrokingColor(0.86f, 0.86f, 0.86f);
        cs.addRect(TABLE_LEFT, baseY - 2f, TABLE_RIGHT - TABLE_LEFT, headerH);
        cs.fill();
        cs.setNonStrokingColor(0f, 0f, 0f);
        drawText(cs, font, 8.5f, COL_DESC, y, "Description");
        drawRight(cs, font, 8.5f, COL_QTT, y, "Qtt");
        drawRight(cs, font, 8.5f, COL_UNIT, y, "Unit Price");
        drawRight(cs, font, 8.5f, COL_DISC, y, "Discount");
        drawRight(cs, font, 8.5f, COL_TAX, y, "Tax %");
        drawRight(cs, font, 8.5f, COL_TOTAL, y, "Total");
        cs.setStrokingColor(0.55f, 0.55f, 0.55f);
        cs.setLineWidth(0.4f);
        float lineY = baseY - 2f;
        cs.moveTo(TABLE_LEFT, lineY);
        cs.lineTo(TABLE_RIGHT, lineY);
        cs.stroke();
        return baseY - 4f;
    }

    private static void drawTableRow(PDPageContentStream cs, PDFont font, InvoiceLine line, float y)
            throws IOException {
        String desc = truncate(line.description(), 52);
        drawText(cs, font, 8f, COL_DESC, y, desc);
        drawRight(cs, font, 8f, COL_QTT, y, InvoiceMoney.formatQuantity(line.quantity()));
        drawRight(cs, font, 8f, COL_UNIT, y, InvoiceMoney.formatMoney(line.unitPrice()));
        drawRight(cs, font, 8f, COL_DISC, y, InvoiceMoney.formatMoney(line.discount()));
        drawRight(cs, font, 8f, COL_TAX, y, InvoiceMoney.formatTax(line.taxPercent()));
        drawRight(cs, font, 8f, COL_TOTAL, y, InvoiceMoney.formatMoney(line.lineTotal()));
        cs.setStrokingColor(0.75f, 0.75f, 0.75f);
        cs.setLineWidth(0.25f);
        float ly = y - 4f;
        cs.moveTo(TABLE_LEFT, ly);
        cs.lineTo(TABLE_RIGHT, ly);
        cs.stroke();
    }

    private static void drawSubtotal(PDPageContentStream cs, PDFont font, BigDecimal subtotal, float y)
            throws IOException {
        float yy = y - 6f;
        drawText(cs, font, 9f, COL_DISC - 40f, yy, "Subtotal");
        drawRight(cs, font, 9f, COL_TOTAL, yy, InvoiceMoney.formatMoney(subtotal));
        cs.setStrokingColor(0f, 0f, 0f);
        cs.setLineWidth(0.6f);
        float ly = yy - 6f;
        cs.moveTo(TABLE_LEFT, ly);
        cs.lineTo(TABLE_RIGHT, ly);
        cs.stroke();
    }

    private static void drawFooter(PDPageContentStream cs, PDFont font, String left, int page, int of)
            throws IOException {
        drawText(cs, font, 7f, MARGIN, 32f, left);
        String label = page + " de " + of;
        float w = textWidth(font, 7f, label);
        drawText(cs, font, 7f, PAGE_W - MARGIN - w, 32f, label);
    }

    private static void drawText(PDPageContentStream cs, PDFont font, float size, float x, float y, String text)
            throws IOException {
        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y);
        cs.showText(safeText(text));
        cs.endText();
    }

    private static void drawRight(PDPageContentStream cs, PDFont font, float size, float rightX, float y, String t)
            throws IOException {
        String text = safeText(t);
        float w = textWidth(font, size, text);
        drawText(cs, font, size, rightX - w, y, text);
    }

    private static float textWidth(PDFont font, float size, String text) throws IOException {
        return font.getStringWidth(text) / 1000f * size;
    }

    private static String safeText(String s) {
        if (s == null) {
            return "";
        }
        return s.replace('\t', ' ');
    }

    private static String truncate(String s, int maxChars) {
        if (s == null) {
            return "";
        }
        if (s.length() <= maxChars) {
            return s;
        }
        return s.substring(0, maxChars - 1) + "…";
    }
}
