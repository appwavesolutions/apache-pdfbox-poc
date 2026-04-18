package com.apachepdfbox.poc.cerfa;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;

/**
 * Point d'entrée pour la tâche Gradle {@code fillCerfa}. Sans argument template, génère le modèle
 * AcroForm interne puis injecte les données d'exemple.
 */
public final class CerfaFillCli {

    private CerfaFillCli() {}

    public static void main(String[] args) throws Exception {
        Path output = Paths.get("build/cerfa/fiche-intervention-remplie.pdf");
        Path template = null;

        for (String arg : args) {
            if (arg.startsWith("--output=")) {
                output = Paths.get(arg.substring("--output=".length()));
            } else if (arg.startsWith("--template=")) {
                String p = arg.substring("--template=".length());
                if (!p.isBlank()) {
                    template = Paths.get(p);
                }
            }
        }

        CerfaFicheData data = CerfaSampleData.interventionDeReference();
        java.nio.file.Files.createDirectories(output.getParent());

        if (template != null) {
            try (PDDocument doc = Loader.loadPDF(template.toFile())) {
                CerfaPdfFiller.fillExternalBestEffort(doc, data);
                doc.save(output.toFile());
            }
        } else {
            try (PDDocument doc = CerfaDemoTemplateFactory.createTemplate()) {
                CerfaPdfFiller.fillDemoTemplate(doc, data);
                doc.save(output.toFile());
            }
        }

        System.out.println("PDF généré : " + output.toAbsolutePath().normalize());
    }
}
