# POC Apache PDFBox — Spring Boot 3 & Gradle

Ce dépôt est une **preuve de concept (POC)** autour de la bibliothèque [**Apache PDFBox**](https://pdfbox.apache.org/) dans une application **Java** basée sur **Spring Boot 3**, construite avec **Gradle**.

L’objectif est de montrer, par des exemples concrets et reproductibles, comment manipuler des documents PDF dans deux cas d’usage fréquents en entreprise : **remplir un modèle existant** et **générer un document entièrement en code**.

---

## Objectifs du POC

- Illustrer l’intégration de **PDFBox** dans une stack **Spring Boot 3** (injection de dépendances, services, éventuellement endpoints REST pour déclencher les traitements).
- Fournir des **exemples lisibles** (code + ressources d’entrée/sortie) pour apprendre ou démarrer un projet similaire.
- Restreindre le périmètre à la **manipulation PDF** (pas de moteur de reporting tiers type JasperReports dans ce README — le focus reste PDFBox).

---

## Prérequis

- **JDK 17+** (recommandé pour Spring Boot 3).
- **Gradle** (wrapper inclus une fois le squelette du projet ajouté).

**Exemple implémenté — fiche d’intervention (PDFBox / AcroForm) :** voir le guide détaillé, les commandes Gradle et les diagrammes dans [README-CERFA.md](README-CERFA.md).

**Exemple implémenté — facture PDF générée from scratch :** [README-INVOICE.md](README-INVOICE.md) (`./gradlew generateInvoice`).

---

## Scénario 1 — Modifier un PDF existant (données à des emplacements précis)

**Contexte :** vous disposez d’un **PDF modèle** (souvent produit par un outil métier ou la direction artistique) et vous devez **y injecter des données** à des **positions définies** (coordonnées, zones de texte, champs de formulaire, etc.).

**Exemples de techniques PDFBox utiles :**

- Dessiner du texte ou des images à des coordonnées fixes sur une page donnée (`PDPageContentStream`).
- Si le PDF contient des **champs AcroForm** : remplir les champs par nom plutôt que par coordonnées (plus robuste aux mises en page).
- Fusionner des pages, ajouter une page, ou superposer un filigrane.

**Livrable attendu dans le repo :** un service (ou un endpoint) qui prend en entrée le modèle PDF + les données métier, et produit le PDF complété.

---

## Scénario 2 — Générer un PDF à partir de zéro (facture multi-pages)

**Contexte :** aucun modèle PDF ; vous **construisez le document en code** : mise en page, polices, tableaux, sauts de page.

**Exemple de document cible — facture :**

- **En-tête** : informations vendeur, numéro de facture, dates.
- **Logo** : image chargée depuis les ressources (`classpath`) ou un chemin configuré.
- **Titre dynamique** : libellé généré selon le contexte (client, période, référence…).
- **Corps** : lignes d’articles, totaux, TVA, conditions de paiement.
- **Plusieurs pages** : gestion explicite des **sauts de page** lorsque le contenu (liste de lignes) dépasse la hauteur utile de la page.

**Livrable attendu dans le repo :** un service qui génère une facture PDF à partir d’un objet métier (DTO ou entité) et illustre la pagination.

---

## Organisation suggérée du code (à adapter)

```
src/main/java/com/apachepdfbox/poc/
  cerfa/           # scénario 1 — formulaire AcroForm (Cerfa)
  invoice/         # scénario 2 — facture PDF from scratch
src/main/resources/
  pdf/             # modèles Cerfa, images de référence
  invoice/         # référence visuelle facture (reference.png)
```

---

## Dépendance Gradle (référence)

À ajouter dans `build.gradle` ou `build.gradle.kts` lorsque le projet sera initialisé :

```gradle
implementation 'org.apache.pdfbox:pdfbox:3.0.3'
```

*(La version exacte pourra être alignée avec la politique de versions du projet.)*

---

## Limites à avoir en tête

- Le positionnement **à la coordonnée** est puissant mais **fragile** si le modèle PDF change ; privilégier les **champs de formulaire** quand c’est possible.
- La génération « from scratch » demande de **coder la mise en page** (marges, hauteurs de ligne, retours à la ligne) — c’est pédagogique et maîtrisable pour des layouts simples ou des factures standards.

---

## Ressources

- [Documentation Apache PDFBox](https://pdfbox.apache.org/)
- [Spring Boot 3 — documentation](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [README-PDFBOX-THEORIE.md](README-PDFBOX-THEORIE.md) — notions PDF/PDFBox utilisées dans le POC (AcroForm, champs, coordonnées, etc.)
- [README-INVOICE.md](README-INVOICE.md) — génération de facture sans modèle PDF (`generateInvoice`)

---

## Licence

À définir selon la politique du dépôt.
