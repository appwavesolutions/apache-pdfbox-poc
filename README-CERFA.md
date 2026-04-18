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
| `CerfaPdfFiller` | Écrit les valeurs dans les champs AcroForm : mapping **exact** pour le modèle démo, **best-effort** pour un PDF externe. |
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
    Doc[(PDDocument)]
  end

  fillCerfa --> FillCli
  listFields --> ListCli
  FillCli --> Sample
  Sample --> Data
  FillCli --> Factory
  FillCli --> Filler
  Factory --> Doc
  Filler --> Doc
  ListCli --> Doc
```

---

## Flux d’exécution `fillCerfa`

Le comportement dépend de la présence d’un **PDF modèle externe** (Cerfa vierge remplissable).

```mermaid
flowchart TD
  A["./gradlew fillCerfa"] --> B{Option -PcerfaTemplate ?}
  B -->|Non| C[CerfaDemoTemplateFactory.createTemplate]
  B -->|Oui| D["Loader.loadPDF(fichier)"]
  C --> E[CerfaPdfFiller.fillDemoTemplate]
  D --> F[CerfaPdfFiller.fillExternalBestEffort]
  E --> G["doc.save(output)"]
  F --> G
  G --> H["build/cerfa/fiche-intervention-remplie.pdf"]
```

---

## Séquence type (sans PDF externe)

```mermaid
sequenceDiagram
  participant G as Gradle fillCerfa
  participant CLI as CerfaFillCli
  participant S as CerfaSampleData
  participant F as CerfaDemoTemplateFactory
  participant P as CerfaPdfFiller
  participant PDF as PDDocument

  G->>CLI: JavaExec main
  CLI->>S: interventionDeReference()
  S-->>CLI: CerfaFicheData
  CLI->>F: createTemplate()
  F-->>CLI: PDDocument (AcroForm vide)
  CLI->>P: fillDemoTemplate(doc, data)
  P->>PDF: setValue sur chaque PDField
  CLI->>PDF: save(chemin sortie)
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
| `./gradlew fillCerfa` | Génère le modèle AcroForm démo, remplit avec `CerfaSampleData`, écrit `build/cerfa/fiche-intervention-remplie.pdf`. |
| `./gradlew fillCerfa -PcerfaTemplate=/abs/cerfa.pdf` | Charge le PDF fourni, tente un remplissage **best-effort** (`fillExternalBestEffort`). |
| `./gradlew listCerfaFields -Ppdf=/abs/modele.pdf` | Affiche les noms qualifiés des champs AcroForm (y compris enfants de groupes). |

Arguments directs (hors Gradle) pour le même `main` que `fillCerfa` :

```text
--output=/chemin/sortie.pdf
--template=/chemin/modele.pdf   (optionnel)
```

---

## Utiliser le Cerfa officiel (PDF éditable)

1. Placer le **PDF vierge** avec champs formulaire (pas un PDF « aplati » image seule).
2. Lancer `./gradlew listCerfaFields -Ppdf=...` et noter les **noms exacts** des champs.
3. Étendre `CerfaPdfFiller.fillExternalBestEffort` : pour chaque donnée métier, ajouter le nom réel dans la liste des candidats passée à `setAny`, ou introduire un fichier de mapping (évolution naturelle du POC).

Sans couche AcroForm, il faudrait une autre stratégie (overlay `PDPageContentStream` avec coordonnées), hors périmètre actuel.

---

## Fichiers et packages

```
src/main/java/com/apachepdfbox/poc/cerfa/
  CerfaFicheData.java
  CerfaSampleData.java
  CerfaDemoTemplateFactory.java
  CerfaPdfFiller.java
  CerfaFillCli.java
  CerfaListFieldsCli.java
src/main/resources/pdf/
  pdfmodele.png          # référence visuelle (optionnelle)
build.gradle.kts         # tâches fillCerfa, listCerfaFields
```

---

## Retour au README principal

[README.md](README.md) — objectifs globaux du POC, scénarios PDF généraux, prérequis.
