package com.apachepdfbox.poc.cerfa;

import java.io.File;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;
import org.apache.pdfbox.pdmodel.interactive.form.PDNonTerminalField;

/** Affiche les noms des champs AcroForm pour calibrer le mapping sur un Cerfa officiel. */
public final class CerfaListFieldsCli {

    private CerfaListFieldsCli() {}

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Usage : ./gradlew listCerfaFields -Ppdf=/chemin/vers/modele.pdf");
            System.err.println("   ou : java ... CerfaListFieldsCli /chemin/vers/modele.pdf");
            System.exit(2);
            return;
        }
        File pdf = new File(args[0]);
        if (!pdf.isFile()) {
            System.err.println("Fichier introuvable : " + pdf.getAbsolutePath());
            System.exit(1);
            return;
        }
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            PDAcroForm acro = doc.getDocumentCatalog().getAcroForm();
            if (acro == null) {
                System.out.println("Aucun AcroForm dans ce PDF (fichier image ou aplati).");
                return;
            }
            List<PDField> fields = acro.getFields();
            System.out.println("Nombre de champs racine : " + fields.size());
            for (PDField f : fields) {
                printField(f, "");
            }
        }
    }

    private static void printField(PDField f, String prefix) {
        String name = f.getFullyQualifiedName();
        System.out.println(prefix + name + "  (" + f.getClass().getSimpleName() + ")");
        if (f instanceof PDNonTerminalField n) {
            for (PDField child : n.getChildren()) {
                printField(child, prefix + "  ");
            }
        }
    }
}
