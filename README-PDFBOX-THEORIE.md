# Notions théoriques Apache PDFBox (liées à ce POC)

Ce document résume les **concepts PDF et les API PDFBox 3** réellement utilisés dans l’implémentation Cerfa (`CerfaOfficial15497Filler`, `CerfaDemoTemplateFactory`, `CerfaPdfFiller`, `CerfaFillCli`, `CerfaListFieldsCli`). Pour le parcours utilisateur et les commandes Gradle, voir [README-CERFA.md](README-CERFA.md).

Référence générale : [documentation Apache PDFBox](https://pdfbox.apache.org/).

---

## 1. Document PDF et `PDDocument`

Un fichier PDF est un graphe d’objets binaires (syntaxe PDF). En PDFBox, **`PDDocument`** est la racine orientée « haut niveau » : il représente le document entier (métadonnées, catalogue, pages, formulaires éventuels).

- **Création** : `new PDDocument()` puis ajout de pages (`addPage`) — utilisé dans `CerfaDemoTemplateFactory`.
- **Lecture** : `Loader.loadPDF(File)` ou `Loader.loadPDF(byte[])` — utilisé dans `CerfaFillCli` (fichier disque ou octets issus du classpath).
- **Fermeture** : `PDDocument` implémente `Closeable` ; un `try-with-resources` garantit la libération des descripteurs et des buffers.

Sous le capot, PDFBox mappe le fichier vers un modèle **COS** (`COSDocument`, dictionnaires et tableaux conformes à la spec PDF). Vous restez en général dans la couche **`PD*`** sans manipuler le COS directement dans ce POC.

---

## 2. Catalogue (`PDDocumentCatalog`) et pages

Le **catalogue** est l’entrée du graphe : il pointe vers la liste des pages et des options globales (dont le formulaire).

- **`doc.getDocumentCatalog()`** donne accès au catalogue.
- **`doc.getPages()`** / **`addPage(PDPage)`** : navigation et construction du document page par page.
- Une **`PDPage`** possède une **médiabox** (rectangle de la feuille, souvent A4), un **flux de contenu** (dessin statique) et éventuellement des **annotations** (dont les widgets de formulaire).

Dans le Cerfa officiel, les champs existent déjà dans le PDF ; dans le modèle démo, une seule page A4 est créée et enrichie.

---

## 3. Rectangle de page et repère (`PDRectangle`)

**`PDRectangle`** décrit un rectangle par **coin inférieur gauche** `(x, y)`, puis **largeur** et **hauteur**, dans l’**espace page** : origine en bas à gauche, axe **x** vers la droite, axe **y** vers le haut (unités **point**, 1 pt = 1/72 pouce).

- **`PDRectangle.A4`** : format usuel 595 × 842 pt.
- Les **widgets** des champs de formulaire sont positionnés avec un `PDRectangle` (zone cliquable et zone d’affichage du texte).

Conséquence pratique : placer un champ « sous le titre » revient à diminuer **y** (ou à calculer `y` depuis le haut de page avec `pageHeight - marge`).

---

## 4. Formulaires AcroForm (`PDAcroForm`)

Un **formulaire interactif** (AcroForm) est une couche optionnelle du PDF : ensemble de **champs** nommés, liés à des **annotations widget** sur les pages.

- **`PDAcroForm`** est rattaché au catalogue : `doc.getDocumentCatalog().setAcroForm(acroForm)`.
- **`acroForm.getField(String partialName)`** : récupère un champ par nom (souvent nom partiel ; les noms qualifiés complets existent pour les champs hiérarchiques).
- **`acroForm.getFields()`** : liste des champs racine (certains sont des conteneurs).

Dans ce POC : le Cerfa officiel expose déjà un `PDAcroForm` ; le modèle démo en crée un et y enregistre des `PDTextField`.

---

## 5. Hiérarchie des champs (`PDField`)

Les champs forment une **arborescence** :

- **`PDField`** : super-type.
- **`PDNonTerminalField`** : groupe (pas de valeur propre) ; possède des **enfants** (`getChildren()`), d’où l’exploration récursive dans `CerfaListFieldsCli`.
- **`PDTerminalField`** : feuille avec valeur (texte, bouton, choix…).

Les noms **complètement qualifiés** (`getFullyQualifiedName()`) concatènent parent et enfant (ex. `Parent.Enfant`). Les outils de liste des champs servent à aligner le code sur les noms réels du PDF.

---

## 6. Champs texte (`PDTextField`)

Représentent une zone de saisie affichée sur la page.

- **`setValue(String)`** : fixe la valeur logique du champ (souvent reflétée dans l’apparence si les apparences sont régénérées).
- **`setMultiline(boolean)`** : autorise plusieurs lignes dans la zone (utilisé pour les blocs adresse dans le modèle démo).
- **`setPartialName` / constructeur** : nom interne du champ, utilisé par `getField`.

Dans `CerfaOfficial15497Filler` et `CerfaPdfFiller.fillDemoTemplate`, la valeur métier est poussée via **`PDTextField.setValue`** lorsque l’objet retourné par `getField` est bien un `PDTextField`.

---

## 7. Cases à cocher (`PDCheckBox`)

Sous-classe de **`PDButton`**. Deux états principaux documentés dans la spec : **Off** et un état **On** nommé (souvent `Yes` ou un nom exporté).

- **`check()`** / **`unCheck()`** : basculent l’état en gérant l’apparence et la valeur PDF.
- Alternative bas niveau : **`setValue(String)`** avec la valeur d’export **On** exacte (dépend du modèle).

Ce POC utilise **`check()` / `unCheck()`** pour les cases « nature d’intervention », fréquences, fuites, réparations, codes ADR, etc.

---

## 8. Boutons radio (`PDButton` + `isRadioButton()`)

Un groupe **radio** est un champ bouton dont les **widgets** enfants sont mutuellement exclusifs : une seule valeur **On** active à la fois.

- **`PDButton.getOnValues()`** : ensemble des noms d’états **On** possibles (hors `Off`).
- **`setValue(String exportName)`** : sélectionne l’option dont l’état On correspond à la chaîne passée.

Dans `CerfaOfficial15497Filler.applySystemePermanent`, le code inspecte **`getOnValues()`** pour choisir une valeur compatible avec « Oui » / « Non » (selon les libellés réels du PDF), avec repli sur la première valeur non `Off`.

---

## 9. Widgets (`PDAnnotationWidget`) et lien page / champ

Un champ visible est relié à la page par une **annotation de type widget** :

- **`PDAnnotationWidget`** : position (`setRectangle`), page (`setWidget` / `setPage`), apparences.
- Lors de la **création** d’un champ dans `CerfaDemoTemplateFactory`, après `new PDTextField(acroForm)`, le premier widget est obtenu via **`getWidgets().get(0)`**, son rectangle est défini, puis l’annotation est ajoutée à **`page.getAnnotations()`**.

Sans ce lien, le champ n’apparaît pas correctement sur la page.

---

## 10. Ressources de formulaire et apparence par défaut (`PDResources`, DA)

Pour que le texte saisi soit **dessiné** avec une police donnée, le formulaire référence des **ressources** (polices, couleurs) et une **chaîne d’apparence par défaut** (**DA**), proche du contenu graphique PDF : opérateurs `Tf` (police), `g` (gris), etc.

- **`acroForm.setDefaultResources(PDResources)`** puis **`resources.add(PDFont)`** : enregistre une police sous un nom interne (`/F1`, etc.).
- **`setDefaultAppearance("/F1 0 Tf 0 g")`** sur le champ : taille `0` peut signifier **auto** (comportement proche d’Acrobat pour l’ajustement).

Le modèle démo embarque **Liberation Sans** via **`PDType0Font.load`** (TTF dans le JAR PDFBox) pour supporter les caractères accentués ; le flux statique utilise **Helvetica** (`PDType1Font`) pour les libellés ASCII.

---

## 11. Drapeau `NeedAppearances`

**`acroForm.setNeedAppearances(true)`** demande aux visionneuses de **régénérer ou compléter** les apparences des champs à partir des valeurs et de la DA, lorsque les apparences ne sont pas entièrement définies dans le fichier.

C’est une aide à l’affichage cohérent après `setValue` ; le rendu final peut encore varier selon le lecteur PDF.

---

## 12. Flux de contenu fixe (`PDPageContentStream`)

Pour dessiner du texte ou des lignes **hors formulaire** (contenu « peint » sur la page) :

- **`PDPageContentStream`** : écrit dans le **flux de contenu** de la page (`beginText`, `setFont`, `newLineAtOffset`, `showText`, `endText`, etc.).

Utilisé dans **`CerfaDemoTemplateFactory.drawStaticLayout`** pour titres et libellés de sections, et dans **`InvoicePdfGenerator`** pour toute la facture (tableau, bandeaux, pagination). Ce n’est **pas** la même chose que remplir un champ AcroForm : le contenu du flux n’est pas éditable comme un champ formulaire. Voir [README-INVOICE.md](README-INVOICE.md).

---

## 13. Polices : Type1 standard vs Type0 (TTF)

- **`PDType1Font` + `Standard14Fonts`** : Helvetica, Times, etc. — **pas d’embarquement** ; jeu de caractères limité (souvent **WinAnsi**), peu adapté aux textes français riches en accents si on reste sur l’ancien pipeline.
- **`PDType0Font`** : police **CIDFont** construite à partir d’un **TTF** ; permet l’**embarquement** et une meilleure couverture Unicode lorsque le TTF est chargé dans le document.

Le POC charge une police fournie avec PDFBox pour les champs du formulaire démo.

---

## 14. Chargement et sauvegarde

- **`Loader.loadPDF`** : analyse le fichier ou les octets et construit un `PDDocument` modifiable en mémoire.
- **`doc.save(File)`** : écrit le résultat ; les incréments / objets orphelins sont gérés par PDFBox selon la version.

Éviter d’ouvrir le **même** fichier en lecture et écriture simultanée sans précaution (risque de corruption) ; ici la sortie est un **autre** chemin (`*_remplie.pdf`).

---

## 15. Tableau récapitulatif « notion → usage dans le repo »

| Notion PDFBox / PDF | Où cela apparaît dans le POC |
|---------------------|------------------------------|
| `PDDocument` | Création démo, chargement Cerfa, sauvegarde |
| `PDPage`, `PDRectangle.A4` | Page unique du modèle démo |
| `PDAcroForm`, `getField`, `getFields` | Tous les remplissages + `CerfaListFieldsCli` |
| `PDTextField`, `setValue`, `setMultiline` | Texte Cerfa officiel, champs démo |
| `PDCheckBox`, `check`, `unCheck` | Cases Cerfa (nature, fuites, fréquence, ADR…) |
| `PDButton`, `isRadioButton`, `getOnValues`, `setValue` | `Bouton_Oui` (détection permanente) |
| `PDNonTerminalField`, `getChildren` | Liste récursive des champs |
| `PDAnnotationWidget`, rectangle, page | Construction des champs démo |
| `PDResources`, DA, `PDType0Font` | Apparence des champs texte démo |
| `setNeedAppearances(true)` | Démo + officiel après modifications |
| `PDPageContentStream`, `PDType1Font` | Libellés statiques démo Cerfa |
| `PDPageContentStream`, `PDType0Font` | Facture **invoice** (texte + traits + rectangles) |
| `Loader.loadPDF` | `CerfaFillCli` (fichier / classpath) |

---

## 16. Ce que ce POC ne couvre pas (volontairement)

- **Signature électronique** (PDSignature), certificats, états de révision.
- **XFA** (formulaires XML anciens) : non supportés de la même manière qu’AcroForm ; le Cerfa ici est en **AcroForm classique**.
- **AP** (apparences) entièrement custom dessinées à la main pour chaque état de case.
- **Linearisation** (« fast web view »), chiffrement, droits d’accès avancés.

Pour aller plus loin, parcourir les **exemples** fournis avec les sources PDFBox (`examples` dans le dépôt Apache) et la spec ISO 32000 (PDF) pour le détail des dictionnaires `AcroForm`, `Field`, `AP`, `DA`.

---

## Liens internes

- [README-CERFA.md](README-CERFA.md) — architecture fonctionnelle du module Cerfa.
- [README.md](README.md) — vue d’ensemble du dépôt.
