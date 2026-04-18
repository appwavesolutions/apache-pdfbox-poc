# Facture PDF « from scratch » — guide d’implémentation

Ce module génère une **facture multi-pages** uniquement avec **Apache PDFBox** (dessin via `PDPageContentStream`), sans modèle PDF ni AcroForm. La mise en page s’inspire de la référence visuelle `pdfagenere.png` (copie optionnelle : `src/main/resources/invoice/reference.png`).

Pour les concepts PDFBox (polices, coordonnées, flux de contenu), voir [README-PDFBOX-THEORIE.md](README-PDFBOX-THEORIE.md).

---

## Objectif

- Construire le document **en code** : en-tête bicolonne, bandeau gris, titre centré souligné, tableau avec en-tête gris, lignes dynamiques, **sous-total**, pied de page et **pagination** (`N de M`).
- Illustrer le **scénario 2** du [README.md](README.md) (génération sans modèle).

---

## Commande Gradle

```bash
./gradlew generateInvoice
```

Sortie par défaut : `build/invoice/facture.pdf`.

Chemin personnalisé :

```bash
./gradlew generateInvoice -PinvoiceOutput=/tmp/minha-fatura.pdf
```

Équivalent en ligne de commande :

```text
java -cp … com.apachepdfbox.poc.invoice.InvoicePdfCli --output=build/invoice/facture.pdf
```

---

## Structure du package

| Fichier | Rôle |
|---------|------|
| `InvoiceParty` | Nom + lignes d’adresse + ligne NIF. |
| `InvoiceLine` | Description, quantité, prix unitaire, remise, % TVA, total ligne. |
| `InvoiceData` | Bandeau, client, émetteur, titre facture, statut, référence, date, lignes, pied de page. |
| `InvoiceMoney` | Format **européen** des montants et des quantités (`2 u`). |
| `InvoiceSampleData` | Jeu de données d’exemple (**50 lignes** ; le nombre de pages suit l’espace réel). |
| `InvoicePdfGenerator` | Dessin PDF (bandeau, colonnes, tableau, sous-total, pied de page). |
| `InvoicePdfCli` | `main` invoqué par Gradle. |

```
src/main/java/com/apachepdfbox/poc/invoice/
  InvoiceParty.java
  InvoiceLine.java
  InvoiceData.java
  InvoiceMoney.java
  InvoiceSampleData.java
  InvoicePdfGenerator.java
  InvoicePdfCli.java
src/main/resources/invoice/
  reference.png            # copie de pdfagenere.png (référence visuelle)
```

---

## Flux de génération (résumé)

```mermaid
flowchart LR
  subgraph data [Données]
    S[InvoiceSampleData]
    D[InvoiceData]
  end
  subgraph pdf [PDFBox]
    G[InvoicePdfGenerator]
    CS[PDPageContentStream]
    DOC[PDDocument]
  end
  S --> D
  D --> G
  G --> CS
  CS --> DOC
```

1. **`InvoicePdfCli`** charge `InvoiceSampleData` (ou plus tard vos propres données).
2. **`InvoicePdfGenerator.generate`** crée un `PDDocument`, une ou plusieurs **`PDPage`** A4.
3. Pour chaque page : ouverture d’un **`PDPageContentStream`**, dessin successif (texte, rectangles, lignes).
4. Les lignes sont **paginées** avec `chunkLinesByAvailableHeight` : on empile des lignes tant qu’il reste assez de hauteur sous l’en-tête (et sous l’en-tête « continuação » des pages suivantes). On ne passe à la **page suivante qu’une fois la page courante pleine** (plus de quota fixe par page). Sur la **dernière page**, une marge verticale est réservée pour la ligne **Subtotal**.
5. **`doc.save`** écrit le fichier final.

---

## Détails de mise en page

- **Repère** : coin bas-gauche, unités **points** (page A4 ≈ 595 × 842).
- **Police** : `PDType0Font` **Liberation Sans** embarquée dans le JAR PDFBox (accents portugais / français).
- **Bandeau** : rectangle gris plein (`setNonStrokingColor` + `addRect` + `fill`).
- **Tableau** : en-tête de colonnes sur fond gris ; séparateurs horizontaux légers (`moveTo` / `lineTo` / `stroke`).
- **Alignement à droite** des colonnes numériques : largeur du texte via `PDFont.getStringWidth` × taille / 1000, puis `newLineAtOffset(rightX - width, y)`.
- **Titre centré** : même calcul de largeur, `x = (pageWidth - w) / 2` ; **soulignement** : segment horizontal sous la baseline.
- **Sous-total** : somme des `lineTotal` des lignes (toutes pages) ; affiché sur la **dernière** page après le tableau.

---

## Évolutions possibles

- Charger les lignes depuis une **API** ou un **CSV** au lieu de `InvoiceSampleData`.
- Ajuster `paginate(firstPage, otherPage)` si l’en-tête change (logo image, adresses plus longues).
- Insérer un **logo** : `PDImageXObject.createFromByteArray` puis `drawImage` dans le flux.
- **TVA** avec exposants (ex. `0,0²`) : dessin d’un petit texte décalé (pas géré dans la v1).

---

## Liens

- [README.md](README.md) — vue d’ensemble du dépôt.
- [README-PDFBOX-THEORIE.md](README-PDFBOX-THEORIE.md) — notions PDFBox.
- [README-CERFA.md](README-CERFA.md) — autre exemple (formulaire AcroForm).
