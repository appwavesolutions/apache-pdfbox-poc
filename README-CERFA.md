# Fiche d’intervention (Cerfa-type) — guide développeur

Ce document décrit **l’implémentation** du remplissage PDF (Apache PDFBox 3) pour une fiche d’intervention de type **Cerfa 15497*03**, telle qu’illustrée par la capture `pdfmodele.png` (référence métier uniquement : ce fichier PNG **n’est pas** posé comme calque dans le PDF généré).

Le [README principal](README.md) reste la vue d’ensemble du dépôt ; tout ce qui concerne **Gradle, les classes et l’extension** du module Cerfa est centralisé ici.

---

## Rôle de chaque brique

| Élément | Rôle |
|--------|------|
| `CerfaFicheData` | Modèle de données (record Java) : une propriété par zone métier à reporter sur la fiche. |
| `CerfaSampleData` | Données d’exemple alignées sur `pdfmodele.png`, pour exécuter le POC sans base ni API. |
| `CerfaDemoTemplateFactory` | Construit en mémoire un **PDF A4** avec une couche **AcroForm** (champs texte nommés + libellés statiques). |
| `CerfaPdfFiller` | Détection du type de formulaire (`fillAuto`) : Cerfa officiel, modèle démo, ou mapping générique. |
| `CerfaOfficial15497Filler` | Remplissage du fichier `cerfa_15497-03.pdf` (champs `Fiche_no`, `Case_Maintenance`, etc.). |
| `CerfaFillCli` | Point d’entrée `main` invoqué par la tâche Gradle `fillCerfa` (arguments `--output=`, `--template=`). |
| `CerfaListFieldsCli` | Affiche la hiérarchie des champs AcroForm d’un PDF fourni (tâche `listCerfaFields`). |

---

## Vue d’ensemble (composants)

```mermaid
flowchart LR
  subgraph gradle [Gradle]
    fillCerfa[fillCerfa]
    listFields[listCerfaFields]
  end

  subgraph cli [CLI Java]
    FillCli[CerfaFillCli]
    ListCli[CerfaListFieldsCli]
  end

  subgraph core [Logique PDFBox]
    Sample[CerfaSampleData]
    Data[CerfaFicheData]
    Factory[CerfaDemoTemplateFactory]
    Filler[CerfaPdfFiller]
    Off[CerfaOfficial15497Filler]
    Doc[(PDDocument)]
  end

  fillCerfa --> FillCli
  listFields --> ListCli
  FillCli --> Sample
  Sample --> Data
  FillCli --> Factory
  FillCli --> Filler
  FillCli --> Off
  Factory --> Doc
  Filler --> Doc
  Off --> Doc
  ListCli --> Doc
```

---

## Flux d’exécution `fillCerfa`

Le **fichier modèle** et le **nom de sortie** sont choisis ainsi : ressource classpath `pdf/cerfa_15497-03.pdf` par défaut, sinon modèle démo généré en mémoire ; sortie `build/cerfa/<stem>_remplie.pdf` sauf si `--output=` / `-PcerfaOutput=`.

```mermaid
flowchart TD
  A["./gradlew fillCerfa"] --> B{--template= ou -PcerfaTemplate ?}
  B -->|Oui| D["Loader.loadPDF(fichier)"]
  B -->|Non| C{Ressource /pdf/cerfa_15497-03.pdf ?}
  C -->|Oui| D2["Loader.loadPDF(bytes classpath)"]
  C -->|Non| C2[CerfaDemoTemplateFactory.createTemplate]
  D --> E[CerfaPdfFiller.fillAuto]
  D2 --> E
  C2 --> E
  E --> G["doc.save(build/cerfa/..._remplie.pdf)"]
```

---

## Séquence type (défaut : Cerfa en ressources)

```mermaid
sequenceDiagram
  participant G as Gradle fillCerfa
  participant CLI as CerfaFillCli
  participant S as CerfaSampleData
  participant L as Loader classpath
  participant P as CerfaPdfFiller
  participant O as CerfaOfficial15497Filler
  participant PDF as PDDocument

  G->>CLI: JavaExec main
  CLI->>S: interventionDeReference()
  S-->>CLI: CerfaFicheData
  CLI->>L: loadPDF(/pdf/cerfa_15497-03.pdf)
  L-->>CLI: PDDocument
  CLI->>P: fillAuto(doc, data)
  P->>O: fill (si champ Fiche_no)
  O->>PDF: textes, cases, radio
  CLI->>PDF: save(build/cerfa/cerfa_15497-03_remplie.pdf)
```

---

## Données vers champs AcroForm (modèle démo)

Le modèle généré par `CerfaDemoTemplateFactory` expose des champs dont le **nom partiel** (`PDField` / `getPartialName`) correspond aux clés ci-dessous. `CerfaPdfFiller.fillDemoTemplate` copie les propriétés du record `CerfaFicheData` vers ces clés.

```mermaid
flowchart LR
  subgraph record [CerfaFicheData]
    R1[ficheNum]
    R2[operateurRaisonSocialeAdresseSiret]
    R3[...]
  end

  subgraph acro [Champs PDF démo]
    A1[ficheNum]
    A2[operateurBloc]
    A3[...]
  end

  R1 --> A1
  R2 --> A2
  R3 --> A3
```

Table de correspondance explicite (extrait ; la liste complète est dans `CerfaPdfFiller.fillDemoTemplate`) :

| Propriété `CerfaFicheData` | Nom du champ AcroForm (démo) |
|---------------------------|--------------------------------|
| `ficheNum` | `ficheNum` |
| `operateurRaisonSocialeAdresseSiret` | `operateurBloc` |
| `numeroAttestationCapacite` | `attestationNum` |
| `detenteurNomAdresseSiret` | `detenteurBloc` |
| `equipementIdentification` | `equipementId` |
| `fluideDenomination` | `fluide` |
| `chargeTotaleKg` | `chargeKg` |
| `tonnageEquivalentCo2` | `tco2` |
| `natureInterventionLibelle` | `natureIntervention` |
| `detecteurIdentification` | `detecteurId` |
| `detecteurControleDate` | `detecteurDate` |
| `systemeDetectionPermanentOuiNon` | `sysPermanent` |
| `frequenceControleLibelle` | `freqControle` |
| `fuitesConstateesOuiNon` | `fuitesOuiNon` |
| `fuiteLocalisation` | `fuiteLoc` |
| `fuiteReparationLibelle` | `fuiteRepar` |
| `fluideViergeKg` | `fluideVierge` |
| `fluideRecupereeTotaleKg` | `fluideRecupTot` |
| `fluideDestineeTraitementKg` | `fluideTraitement` |
| `adrDenominationLibelle` | `adrLibelle` |
| `destinationFluideRecupere` | `destination` |
| `observations` | `observations` |
| Signatures opérateur / détenteur | `signOpNom`, `signOpQualite`, `signOpDate`, `signDetNom`, `signDetQualite`, `signDetDate` |

---

## Commandes Gradle

| Commande | Effet |
|----------|--------|
| `./gradlew fillCerfa` | Charge `src/main/resources/pdf/cerfa_15497-03.pdf`, remplit via `CerfaOfficial15497Filler`, écrit `build/cerfa/cerfa_15497-03_remplie.pdf`. |
| `./gradlew fillCerfa -PcerfaTemplate=/abs/autre.pdf` | Charge le PDF indiqué ; `fillAuto` choisit le remplissage (officiel si champ `Fiche_no` présent, sinon démo ou best-effort). |
| `./gradlew fillCerfa -PcerfaOutput=/abs/sortie.pdf` | Force le chemin de sortie. |
| `./gradlew listCerfaFields -Ppdf=/abs/modele.pdf` | Affiche les noms qualifiés des champs AcroForm (y compris enfants de groupes). |

Arguments directs (hors Gradle) pour le même `main` que `fillCerfa` :

```text
--output=/chemin/sortie.pdf
--template=/chemin/modele.pdf   (optionnel)
```

Sans `--output`, la sortie est `build/cerfa/<nom_du_pdf_sans_extension>_remplie.pdf` (ex. `mon-modele_remplie.pdf`).

---

## Cerfa officiel `cerfa_15497-03.pdf`

Le fichier **éditable** est versionné sous `src/main/resources/pdf/cerfa_15497-03.pdf`. Le remplissage dédié est dans `CerfaOfficial15497Filler` (textes, cases à cocher, bouton radio `Bouton_Oui`, grilles fréquence / ADR selon heuristiques sur les libellés de `CerfaFicheData`).

Pour un **autre** PDF administratif, lancer `listCerfaFields`, puis étendre `CerfaOfficial15497Filler` ou `fillExternalBestEffort`, ou ajouter un fichier de mapping.

Sans couche AcroForm, il faudrait une autre stratégie (overlay `PDPageContentStream` avec coordonnées), hors périmètre actuel.

---

## Fichiers et packages

```
src/main/java/com/apachepdfbox/poc/cerfa/
  CerfaFicheData.java
  CerfaSampleData.java
  CerfaDemoTemplateFactory.java
  CerfaOfficial15497Filler.java
  CerfaPdfFiller.java
  CerfaFillCli.java
  CerfaListFieldsCli.java
src/main/resources/pdf/
  cerfa_15497-03.pdf     # modèle officiel remplissable (classpath)
  pdfmodele.png          # référence visuelle (optionnelle)
build.gradle.kts         # tâches fillCerfa, listCerfaFields
```

---

## Notions PDFBox (théorie)

Les concepts PDF et les classes PDFBox utilisés (AcroForm, champs texte / cases / radio, widgets, DA, `Loader`, etc.) sont détaillés dans [README-PDFBOX-THEORIE.md](README-PDFBOX-THEORIE.md).

---

## Retour au README principal

[README.md](README.md) — objectifs globaux du POC, scénarios PDF généraux, prérequis.
