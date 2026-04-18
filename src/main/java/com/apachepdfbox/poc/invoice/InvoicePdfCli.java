package com.apachepdfbox.poc.invoice;

import java.nio.file.Path;
import java.nio.file.Paths;

/** Point d'entrée pour la tâche Gradle {@code generateInvoice}. */
public final class InvoicePdfCli {

    private InvoicePdfCli() {}

    public static void main(String[] args) throws Exception {
        Path output = Paths.get("build/invoice/facture.pdf");
        for (String arg : args) {
            if (arg.startsWith("--output=")) {
                output = Paths.get(arg.substring("--output=".length()));
            }
        }
        InvoiceData data = InvoiceSampleData.angolaSample();
        InvoicePdfGenerator.generate(data, output);
        System.out.println("Facture PDF : " + output.toAbsolutePath().normalize());
    }
}
