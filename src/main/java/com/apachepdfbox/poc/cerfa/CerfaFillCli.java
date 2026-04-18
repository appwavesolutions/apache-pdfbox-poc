package com.apachepdfbox.poc.cerfa;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;

/**
 * Point d'entrée pour la tâche Gradle {@code fillCerfa}.
 *
 * <p>Par défaut : charge {@code /pdf/cerfa_15497-03.pdf} depuis le classpath (ressources), remplit le
 * Cerfa officiel, écrit {@code build/cerfa/cerfa_15497-03_remplie.pdf}. Sinon, si le fichier ressource
 * est absent, génère le modèle AcroForm démo vers {@code build/cerfa/fiche-intervention_remplie.pdf}.
 *
 * <p>Sans {@code --output=}, le fichier de sortie est {@code <nom_du_modele_sans_extension>_remplie.pdf}
 * dans {@code build/cerfa/}.
 */
public final class CerfaFillCli {

    public static final String OFFICIAL_CERFA_RESOURCE = "/pdf/cerfa_15497-03.pdf";

    private CerfaFillCli() {}

    public static void main(String[] args) throws Exception {
        Path outputPathArg = null;
        Path templatePath = null;

        for (String arg : args) {
            if (arg.startsWith("--output=")) {
                outputPathArg = Paths.get(arg.substring("--output=".length()));
            } else if (arg.startsWith("--template=")) {
                String p = arg.substring("--template=".length());
                if (!p.isBlank()) {
                    templatePath = Paths.get(p);
                }
            }
        }

        CerfaFicheData data = CerfaSampleData.interventionDeReference();

        Path buildCerfa = Paths.get("build/cerfa");
        Files.createDirectories(buildCerfa);

        Path output;
        if (outputPathArg != null) {
            output = outputPathArg;
            if (output.getParent() != null) {
                Files.createDirectories(output.getParent());
            }
        } else {
            String stem = resolveStemForOutput(templatePath);
            output = buildCerfa.resolve(stem + "_remplie.pdf");
        }

        try (PDDocument doc = openDocument(templatePath)) {
            CerfaPdfFiller.fillAuto(doc, data);
            doc.save(output.toFile());
        }

        System.out.println("PDF généré : " + output.toAbsolutePath().normalize());
    }

    private static String resolveStemForOutput(Path templatePath) {
        if (templatePath != null) {
            String fileName = templatePath.getFileName().toString();
            int dot = fileName.lastIndexOf('.');
            return dot > 0 ? fileName.substring(0, dot) : fileName;
        }
        try (InputStream in = CerfaFillCli.class.getResourceAsStream(OFFICIAL_CERFA_RESOURCE)) {
            if (in != null) {
                return "cerfa_15497-03";
            }
        } catch (Exception ignored) {
            // fall through
        }
        return "fiche-intervention";
    }

    private static PDDocument openDocument(Path templatePath) throws Exception {
        if (templatePath != null) {
            return Loader.loadPDF(templatePath.toFile());
        }
        try (InputStream in = CerfaFillCli.class.getResourceAsStream(OFFICIAL_CERFA_RESOURCE)) {
            if (in != null) {
                return Loader.loadPDF(in.readAllBytes());
            }
        }
        return CerfaDemoTemplateFactory.createTemplate();
    }
}
