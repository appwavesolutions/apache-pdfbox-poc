package com.apachepdfbox.poc.invoice;

import java.math.BigDecimal;

/** Ligne de facture (quantités et montants en unité monétaire). */
public record InvoiceLine(
        String description,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal discount,
        BigDecimal taxPercent,
        BigDecimal lineTotal) {}
