package com.apachepdfbox.poc.cerfa;

/**
 * Jeu de données correspondant à l'exemple illustré (pdfmodele.png).
 */
public final class CerfaSampleData {

    private CerfaSampleData() {}

    public static CerfaFicheData interventionDeReference() {
        return new CerfaFicheData(
                "533",
                "BOURGOGNE CLIMATIQUE, 9 AVENUE DE LA GARE, 71170 CHAUFFAILLES - SIRET 25369990000233",
                "CAPTFF8963308",
                "DUPOND MAURICE, 9 AVENUE DE LA REPUBLIQUE, 69007 LYON",
                "monosplit GREE série Pular taille g",
                "R-32",
                "0.48",
                "",
                "Maintenance de l'équipement",
                "ZS562322",
                "07 / 03 / 2024",
                "OUI",
                "12 mois (équipements HFC avec système permanent de détection de fuites)",
                "OUI",
                "Détendeur",
                "Réalisée",
                "0.48",
                "0,12",
                "0,12",
                "Autres cas de fluides frigorigènes inflammables",
                "GAZECHIM FROID - 2 BD DUGUESCLIN - 34500 BEZIERS",
                "",
                "M. BERNARD FROID",
                "TECHNICIEN INSTALLATION",
                "07/03/24 BF",
                "M. DUPOND MAURICE",
                "PROPRIETAIRE",
                "07/03/24 DM"
        );
    }
}
