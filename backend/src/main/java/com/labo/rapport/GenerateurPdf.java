package com.labo.rapport;

import com.labo.common.LaboProperties;
import com.labo.demande.Demande;
import com.labo.patient.Patient;
import com.labo.resultat.Indicateur;
import com.labo.resultat.Resultat;
import com.labo.resultat.VersionResultat;
import com.lowagie.text.*;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * M8 – Mise en page du compte rendu PDF avec OpenPDF :
 * en-tête du laboratoire, identité du patient, tableau examen / résultat /
 * valeurs de référence / interprétation, commentaire, signature du biologiste.
 */
@Component
public class GenerateurPdf {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter JOUR_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    private static final Color TEAL = new Color(13, 115, 119);
    private static final Color GRIS_CLAIR = new Color(240, 244, 245);
    private static final Color GRIS = new Color(110, 117, 125);
    private static final Color ROUGE = new Color(192, 57, 43);
    private static final Color BLEU = new Color(41, 98, 166);

    private final LaboProperties props;

    public GenerateurPdf(LaboProperties props) {
        this.props = props;
    }

    private static Font police(float taille, int style, Color couleur) {
        Font f = FontFactory.getFont(FontFactory.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED, taille, style);
        f.setColor(couleur);
        return f;
    }

    public byte[] generer(Demande d, List<Resultat> resultats, CompteRendu cr, LocalDateTime datePrelevement) {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 36, 36);
        try {
            PdfWriter.getInstance(doc, sortie);
            doc.addTitle("Compte rendu " + d.getNumero());
            doc.addAuthor(props.laboratoire().nom());
            doc.open();

            entete(doc, d, cr);
            identite(doc, d, datePrelevement);
            tableauResultats(doc, resultats);
            commentaire(doc, resultats);
            signature(doc, cr);
        } catch (DocumentException e) {
            throw new IllegalStateException("Génération du PDF impossible", e);
        } finally {
            if (doc.isOpen()) doc.close();
        }
        return sortie.toByteArray();
    }

    /* ------------------------------ En-tête ------------------------------ */

    private void entete(Document doc, Demande d, CompteRendu cr) throws DocumentException {
        PdfPTable t = new PdfPTable(new float[]{3, 2});
        t.setWidthPercentage(100);

        PdfPCell gauche = sansBord();
        gauche.addElement(new Paragraph(props.laboratoire().nom(), police(14, Font.BOLD, TEAL)));
        gauche.addElement(new Paragraph(props.laboratoire().adresse(), police(9, Font.NORMAL, GRIS)));
        gauche.addElement(new Paragraph("Tél. " + props.laboratoire().telephone(), police(9, Font.NORMAL, GRIS)));
        t.addCell(gauche);

        PdfPCell droite = sansBord();
        droite.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph titre = new Paragraph("COMPTE RENDU D'ANALYSES", police(12, Font.BOLD, Color.BLACK));
        titre.setAlignment(Element.ALIGN_RIGHT);
        droite.addElement(titre);
        Paragraph num = new Paragraph("Demande n° " + d.getNumero(), police(10, Font.NORMAL, Color.BLACK));
        num.setAlignment(Element.ALIGN_RIGHT);
        droite.addElement(num);
        Paragraph date = new Paragraph("Validé le " + cr.getDateGeneration().format(JOUR_HEURE), police(9, Font.NORMAL, GRIS));
        date.setAlignment(Element.ALIGN_RIGHT);
        droite.addElement(date);
        t.addCell(droite);

        doc.add(t);
        doc.add(filet());
    }

    /* ------------------------- Identité du patient ----------------------- */

    private void identite(Document doc, Demande d, LocalDateTime datePrelevement) throws DocumentException {
        Patient p = d.getPatient();
        PdfPTable t = new PdfPTable(new float[]{1.3f, 2.2f, 1.3f, 2.2f});
        t.setWidthPercentage(100);
        t.setSpacingBefore(8);
        t.setSpacingAfter(12);

        ligneIdentite(t, "Patient", p.getNom() + " " + p.getPrenom(), "N° de dossier", p.getNumeroDossier());
        ligneIdentite(t, "Sexe / âge", (p.getSexe().name().equals("M") ? "Masculin" : "Féminin")
                        + " – " + p.age(LocalDate.now()) + " ans",
                "Né(e) le", p.getDateNaissance().format(JOUR));
        ligneIdentite(t, "Prescripteur", d.getMedecinPrescripteur() == null ? "—" : d.getMedecinPrescripteur(),
                "Prélèvement", datePrelevement == null ? "—" : datePrelevement.format(JOUR_HEURE));
        doc.add(t);
    }

    private void ligneIdentite(PdfPTable t, String l1, String v1, String l2, String v2) {
        for (String[] paire : new String[][]{{l1, v1}, {l2, v2}}) {
            PdfPCell lib = new PdfPCell(new Phrase(paire[0], police(8.5f, Font.NORMAL, GRIS)));
            lib.setBorder(Rectangle.NO_BORDER);
            lib.setBackgroundColor(GRIS_CLAIR);
            lib.setPadding(5);
            t.addCell(lib);
            PdfPCell val = new PdfPCell(new Phrase(paire[1], police(9.5f, Font.BOLD, Color.BLACK)));
            val.setBorder(Rectangle.NO_BORDER);
            val.setBackgroundColor(GRIS_CLAIR);
            val.setPadding(5);
            t.addCell(val);
        }
    }

    /* ------------------------- Tableau des résultats --------------------- */

    private void tableauResultats(Document doc, List<Resultat> resultats) throws DocumentException {
        PdfPTable t = new PdfPTable(new float[]{3.2f, 1.4f, 1.3f, 1.8f, 1.3f});
        t.setWidthPercentage(100);
        t.setHeaderRows(1);
        for (String titre : new String[]{"Examen", "Résultat", "Unité", "Valeurs de référence", "Interprétation"}) {
            PdfPCell c = new PdfPCell(new Phrase(titre, police(9, Font.BOLD, Color.WHITE)));
            c.setBackgroundColor(TEAL);
            c.setPadding(6);
            c.setBorderColor(TEAL);
            t.addCell(c);
        }

        // Regroupement par famille (Hématologie, Biochimie…)
        Map<String, List<Resultat>> parFamille = new LinkedHashMap<>();
        for (Resultat r : resultats) {
            parFamille.computeIfAbsent(r.getLigneDemande().getExamen().getFamille().getLibelle(), k -> new ArrayList<>()).add(r);
        }
        List<String> notes = new ArrayList<>();
        for (var entree : parFamille.entrySet()) {
            PdfPCell famille = new PdfPCell(new Phrase(entree.getKey().toUpperCase(), police(8.5f, Font.BOLD, TEAL)));
            famille.setColspan(5);
            famille.setBackgroundColor(GRIS_CLAIR);
            famille.setPadding(5);
            famille.setBorderColor(GRIS_CLAIR);
            t.addCell(famille);

            for (Resultat r : entree.getValue()) {
                var e = r.getLigneDemande().getExamen();
                boolean horsNorme = r.getIndicateur() == Indicateur.BAS || r.getIndicateur() == Indicateur.ELEVE;
                String marque = "";
                if (!r.getVersions().isEmpty()) {
                    notes.add(note(e.getCode(), r.getVersions().get(0)));
                    marque = " (" + notes.size() + ")";
                }
                cellule(t, e.getLibelle() + " (" + e.getCode() + ")", police(9, Font.NORMAL, Color.BLACK), Element.ALIGN_LEFT);
                cellule(t, (r.getValeur() == null ? "—" : r.getValeur()) + marque,
                        police(9.5f, Font.BOLD, horsNorme ? couleur(r.getIndicateur()) : Color.BLACK), Element.ALIGN_CENTER);
                cellule(t, e.getUnite(), police(9, Font.NORMAL, GRIS), Element.ALIGN_CENTER);
                cellule(t, bornes(r), police(9, Font.NORMAL, GRIS), Element.ALIGN_CENTER);
                cellule(t, interpretation(r.getIndicateur()),
                        police(9, horsNorme ? Font.BOLD : Font.NORMAL, couleur(r.getIndicateur())), Element.ALIGN_CENTER);
            }
        }
        doc.add(t);

        for (int i = 0; i < notes.size(); i++) {
            Paragraph n = new Paragraph("(" + (i + 1) + ") " + notes.get(i), police(8, Font.ITALIC, GRIS));
            n.setSpacingBefore(i == 0 ? 6 : 0);
            doc.add(n);
        }
    }

    private static String note(String code, VersionResultat v) {
        return code + " corrigé le " + v.getDateModif().format(JOUR_HEURE) + " par " + v.getAuteur().nomComplet()
                + " (ancienne valeur : " + v.getAncienneValeur() + ") – motif : " + v.getMotif();
    }

    private static void cellule(PdfPTable t, String texte, Font f, int alignement) {
        PdfPCell c = new PdfPCell(new Phrase(texte == null ? "" : texte, f));
        c.setHorizontalAlignment(alignement);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(5);
        c.setBorderColor(new Color(220, 224, 228));
        t.addCell(c);
    }

    private static String bornes(Resultat r) {
        return r.reference().map(v -> nombre(v.getValeurMin()) + " – " + nombre(v.getValeurMax())).orElse("—");
    }

    private static String nombre(Double d) {
        if (d == null) return "";
        return d == Math.rint(d) ? String.valueOf(d.longValue()) : String.valueOf(d).replace('.', ',');
    }

    private static String interpretation(Indicateur i) {
        if (i == null) return "—";
        return switch (i) {
            case NORMAL -> "Normal";
            case BAS -> "Bas";
            case ELEVE -> "Élevé";
        };
    }

    private static Color couleur(Indicateur i) {
        if (i == Indicateur.BAS) return BLEU;
        if (i == Indicateur.ELEVE) return ROUGE;
        return Color.BLACK;
    }

    /* ------------------------ Commentaire et signature -------------------- */

    private void commentaire(Document doc, List<Resultat> resultats) throws DocumentException {
        List<String> hors = resultats.stream()
                .filter(r -> r.getIndicateur() == Indicateur.BAS || r.getIndicateur() == Indicateur.ELEVE)
                .map(r -> r.getLigneDemande().getExamen().getCode())
                .toList();
        String texte = hors.isEmpty()
                ? "Tous les résultats se situent dans les valeurs de référence."
                : hors.size() + " résultat(s) hors des valeurs de référence : " + String.join(", ", hors)
                  + ". À interpréter par le médecin prescripteur selon le contexte clinique.";
        Paragraph titre = new Paragraph("Commentaire", police(10, Font.BOLD, TEAL));
        titre.setSpacingBefore(14);
        doc.add(titre);
        doc.add(new Paragraph(texte, police(9.5f, Font.NORMAL, Color.BLACK)));
    }

    private void signature(Document doc, CompteRendu cr) throws DocumentException {
        Paragraph p = new Paragraph("Validé par Dr " + cr.getSignataire().nomComplet() + ", biologiste, le "
                + cr.getDateGeneration().format(JOUR_HEURE) + ".", police(9.5f, Font.BOLD, Color.BLACK));
        p.setAlignment(Element.ALIGN_RIGHT);
        p.setSpacingBefore(24);
        doc.add(p);

        doc.add(filet());
        Paragraph pied = new Paragraph("Document généré le " + LocalDateTime.now().format(JOUR_HEURE)
                + ". Ce compte rendu ne remplace pas l'avis de votre médecin.", police(7.5f, Font.ITALIC, GRIS));
        pied.setAlignment(Element.ALIGN_CENTER);
        doc.add(pied);
    }

    /* ------------------------------- Outils ------------------------------ */

    private static PdfPCell sansBord() {
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.NO_BORDER);
        return c;
    }

    private static Paragraph filet() {
        PdfPTable ligne = new PdfPTable(1);
        ligne.setWidthPercentage(100);
        PdfPCell c = new PdfPCell(new Phrase(" ", police(2, Font.NORMAL, Color.WHITE)));
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(TEAL);
        c.setBorderWidth(1.2f);
        ligne.addCell(c);
        Paragraph p = new Paragraph();
        p.add(ligne);
        return p;
    }
}
