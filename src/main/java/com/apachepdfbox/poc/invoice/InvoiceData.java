package com.apachepdfbox.poc.invoice;

import java.util.List;

/** Données complètes d’une facture (mise en page « from scratch »). */
public record InvoiceData(
        String topGrayBanner,
        InvoiceParty client,
        InvoiceParty issuer,
        String invoiceNumberLabel,
        String statusLabel,
        String descriptionNote,
        String reference,
        String dateLabel,
        List<InvoiceLine> lines,
        String footerLeft) {}
