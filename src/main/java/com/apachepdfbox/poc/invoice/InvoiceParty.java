package com.apachepdfbox.poc.invoice;

import java.util.List;

/** Bloc adresse (client ou émetteur). */
public record InvoiceParty(String name, List<String> addressLines, String nifLine) {}
