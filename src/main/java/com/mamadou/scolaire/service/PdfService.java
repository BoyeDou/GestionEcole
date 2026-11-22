package com.mamadou.scolaire.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.mamadou.scolaire.domain.Bulletin;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Inscription;
import com.mamadou.scolaire.domain.Matiere;
import com.mamadou.scolaire.domain.Note;
import com.mamadou.scolaire.domain.Paiement;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

/**
 * Generation des documents PDF (recus de paiement et bulletins).
 */
@Service
public class PdfService {

    private static final Logger LOG = LoggerFactory.getLogger(PdfService.class);

    private static final Color NAVY = new Color(22, 48, 92);

    private static final Color GOLD = new Color(227, 189, 99);

    private static final Color LIGHT = new Color(241, 245, 249);

    public byte[] recuPaiement(Paiement paiement) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 42, 42, 40, 42);
            PdfWriter.getInstance(document, out);
            document.open();

            Eleve eleve = paiement.getEleve();
            ajouterEntete(document, "REÇU DE PAIEMENT", "Reçu n° PAIE-" + paiement.getId());
            ajouterBlocInfos(
                document,
                new String[][] {
                    { "Élève", nomComplet(eleve) },
                    { "Matricule", eleve == null ? "—" : texte(eleve.getMatricule()) },
                    { "Classe", classeDe(eleve) },
                    { "Date du paiement", paiement.getDatepaiement() == null ? "—" : paiement.getDatepaiement().toString() },
                }
            );

            PdfPTable table = new PdfPTable(new float[] { 3, 2, 2, 2 });
            table.setWidthPercentage(100);
            table.setSpacingBefore(16);
            ajouterEnteteTableau(table, "Libellé", "Facture", "Mode", "Montant");
            ajouterCellule(table, texte(paiement.getLibelle()), false);
            ajouterCellule(table, texte(paiement.getFacture()), false);
            ajouterCellule(table, texte(paiement.getModepaiement()), false);
            ajouterCellule(table, montant(paiement.getMontant()), true);

            document.add(table);

            Paragraph total = new Paragraph(
                "Montant total : " + montant(paiement.getMontant()),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, NAVY)
            );
            total.setAlignment(Element.ALIGN_RIGHT);
            total.setSpacingBefore(12);
            document.add(total);

            if (paiement.isAnnule()) {
                Paragraph annule = new Paragraph(
                    "PAIEMENT ANNULÉ" + (paiement.getMotifAnnulation() == null ? "" : " — " + paiement.getMotifAnnulation()),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(185, 28, 28))
                );
                annule.setAlignment(Element.ALIGN_CENTER);
                annule.setSpacingBefore(12);
                document.add(annule);
            }

            Paragraph mention = new Paragraph(
                "Ce reçu atteste du paiement enregistré dans la plateforme Dou School. Il est généré automatiquement.",
                FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(100, 116, 139))
            );
            mention.setSpacingBefore(18);
            document.add(mention);

            ajouterPiedSignature(document, "Le service comptable");
            ajouterQr(document, "DOU-SCHOOL|RECU|" + paiement.getId() + "|" + paiement.getMontant() + "|" + paiement.getDatepaiement());
            document.close();
            return out.toByteArray();
        } catch (Exception exception) {
            LOG.error("Impossible de generer le recu du paiement {}", paiement.getId(), exception);
            throw new IllegalStateException("Impossible de générer le reçu de paiement", exception);
        }
    }

    public byte[] bulletin(Eleve eleve, Integer semestre, List<Note> notes, Bulletin bulletin) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 42, 42, 40, 42);
            PdfWriter.getInstance(document, out);
            document.open();

            ajouterEntete(document, "BULLETIN DE NOTES", "Semestre " + semestre + " — " + LocalDate.now().getYear());
            ajouterBlocInfos(
                document,
                new String[][] {
                    { "Élève", nomComplet(eleve) },
                    { "Matricule", eleve == null ? "—" : texte(eleve.getMatricule()) },
                    { "Classe", classeDe(eleve) },
                    { "Année scolaire", anneeScolaireDe(eleve) },
                }
            );

            Map<String, List<Note>> notesParMatiere = notes
                .stream()
                .filter(note -> note.getMatiere() != null)
                .collect(
                    Collectors.groupingBy(
                        note -> note.getMatiere().getNommatiere() == null ? "Matière" : note.getMatiere().getNommatiere(),
                        LinkedHashMap::new,
                        Collectors.toList()
                    )
                );

            PdfPTable table = new PdfPTable(new float[] { 3, 1.2f, 1.4f, 1.6f, 2.2f });
            table.setWidthPercentage(100);
            table.setSpacingBefore(16);
            ajouterEnteteTableau(table, "Matière", "Coeff.", "Notes", "Moyenne", "Appréciation");

            double totalPondere = 0d;
            double totalCoefficients = 0d;
            for (Map.Entry<String, List<Note>> entry : notesParMatiere.entrySet()) {
                List<Note> notesMatiere = entry.getValue();
                double moyenne = notesMatiere
                    .stream()
                    .mapToDouble(note -> note.getValeur() == null ? 0d : note.getValeur())
                    .average()
                    .orElse(0d);
                Matiere matiere = notesMatiere.get(0).getMatiere();
                double coefficient = matiere.getCoefficient() == null ? 1d : matiere.getCoefficient();
                totalPondere += moyenne * coefficient;
                totalCoefficients += coefficient;

                ajouterCellule(table, entry.getKey(), false);
                ajouterCellule(table, String.valueOf(coefficient), false);
                ajouterCellule(table, String.valueOf(notesMatiere.size()), false);
                ajouterCellule(table, formatNote(moyenne), true);
                ajouterCellule(table, appreciation(moyenne), false);
            }
            document.add(table);

            double moyenneGenerale = totalCoefficients == 0d ? 0d : totalPondere / totalCoefficients;
            Paragraph moyenne = new Paragraph(
                "Moyenne générale : " + formatNote(moyenneGenerale) + " / 20",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, NAVY)
            );
            moyenne.setSpacingBefore(14);
            document.add(moyenne);

            if (bulletin != null && bulletin.getRang() != null) {
                Paragraph rang = new Paragraph("Rang : " + bulletin.getRang(), FontFactory.getFont(FontFactory.HELVETICA, 11));
                document.add(rang);
            }
            String appreciationGenerale =
                bulletin == null || bulletin.getAppreciation() == null ? appreciation(moyenneGenerale) : bulletin.getAppreciation();
            Paragraph appreciation = new Paragraph(
                "Appréciation : " + appreciationGenerale,
                FontFactory.getFont(FontFactory.HELVETICA, 11)
            );
            appreciation.setSpacingBefore(6);
            document.add(appreciation);

            ajouterPiedSignature(document, "Le Directeur");
            ajouterQr(
                document,
                "DOU-SCHOOL|BULLETIN|" + (eleve == null ? "" : eleve.getMatricule()) + "|S" + semestre + "|" + formatNote(moyenneGenerale)
            );
            document.close();
            return out.toByteArray();
        } catch (Exception exception) {
            LOG.error("Impossible de generer le bulletin de l'eleve {}", eleve == null ? null : eleve.getId(), exception);
            throw new IllegalStateException("Impossible de générer le bulletin", exception);
        }
    }

    private void ajouterEntete(Document document, String titre, String sousTitre) throws Exception {
        PdfPTable header = new PdfPTable(new float[] { 1.2f, 4, 1.2f });
        header.setWidthPercentage(100);

        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(0);
        try (InputStream in = new ClassPathResource("pdf/douschool.jpg").getInputStream()) {
            Image logo = Image.getInstance(in.readAllBytes());
            logo.scaleToFit(58, 58);
            logoCell.addElement(logo);
        } catch (Exception exception) {
            LOG.debug("Logo PDF indisponible", exception);
        }
        header.addCell(logoCell);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(0);
        titleCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        titleCell.addElement(new Paragraph("DOU SCHOOL", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, NAVY)));
        titleCell.addElement(new Paragraph(titre, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, GOLD)));
        titleCell.addElement(new Paragraph(sousTitre, FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(100, 116, 139))));
        header.addCell(titleCell);

        PdfPCell qrCell = new PdfPCell();
        qrCell.setBorder(0);
        qrCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        qrCell.addElement(qr("DOU-SCHOOL|" + titre));
        header.addCell(qrCell);

        document.add(header);
        Paragraph line = new Paragraph(" ", FontFactory.getFont(FontFactory.HELVETICA, 2));
        line.setSpacingAfter(8);
        document.add(line);
    }

    private void ajouterBlocInfos(Document document, String[][] lignes) {
        PdfPTable table = new PdfPTable(new float[] { 1.4f, 3.6f });
        table.setWidthPercentage(100);
        table.setSpacingBefore(8);
        for (String[] ligne : lignes) {
            PdfPCell label = new PdfPCell(new Phrase(ligne[0], FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, NAVY)));
            label.setBackgroundColor(LIGHT);
            label.setBorder(0);
            label.setPadding(6);
            table.addCell(label);
            PdfPCell value = new PdfPCell(new Phrase(ligne[1], FontFactory.getFont(FontFactory.HELVETICA, 9)));
            value.setBorder(0);
            value.setPadding(6);
            table.addCell(value);
        }
        document.add(table);
    }

    private void ajouterEnteteTableau(PdfPTable table, String... entetes) {
        for (String entete : entetes) {
            PdfPCell cell = new PdfPCell(new Phrase(entete, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)));
            cell.setBackgroundColor(NAVY);
            cell.setPadding(6);
            table.addCell(cell);
        }
    }

    private void ajouterCellule(PdfPTable table, String valeur, boolean gras) {
        PdfPCell cell = new PdfPCell(
            new Phrase(texte(valeur), FontFactory.getFont(gras ? FontFactory.HELVETICA_BOLD : FontFactory.HELVETICA, 9))
        );
        cell.setPadding(6);
        table.addCell(cell);
    }

    private void ajouterPiedSignature(Document document, String libelle) throws Exception {
        PdfPTable footer = new PdfPTable(new float[] { 1, 1 });
        footer.setWidthPercentage(100);
        footer.setSpacingBefore(34);
        for (int i = 0; i < 2; i++) {
            PdfPCell cell = new PdfPCell();
            cell.setBorder(0);
            cell.setPadding(10);
            cell.addElement(new Paragraph(" ", FontFactory.getFont(FontFactory.HELVETICA, 18)));
            cell.addElement(
                new Paragraph(
                    i == 0 ? libelle : "Signature et cachet",
                    FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(100, 116, 139))
                )
            );
            footer.addCell(cell);
        }
        document.add(footer);
    }

    private void ajouterQr(Document document, String contenu) throws Exception {
        Image qr = qr(contenu);
        qr.setAlignment(Element.ALIGN_RIGHT);
        document.add(qr);
    }

    private Image qr(String contenu) throws Exception {
        BitMatrix matrix = new QRCodeWriter().encode(contenu, BarcodeFormat.QR_CODE, 140, 140);
        BufferedImage buffered = MatrixToImageWriter.toBufferedImage(matrix);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(buffered, "png", out);
        Image image = Image.getInstance(out.toByteArray());
        image.scaleToFit(64, 64);
        return image;
    }

    private String nomComplet(Eleve eleve) {
        if (eleve == null) {
            return "—";
        }
        return ((texte(eleve.getPrenom()) + " " + texte(eleve.getNom())).trim());
    }

    private String classeDe(Eleve eleve) {
        if (eleve == null || eleve.getInscriptions() == null) {
            return "—";
        }
        return eleve
            .getInscriptions()
            .stream()
            .filter(inscription -> !inscription.isArchive())
            .map(Inscription::getClasse)
            .filter(Objects::nonNull)
            .map(classe -> texte(classe.getNomclasse()))
            .findFirst()
            .orElse("—");
    }

    private String anneeScolaireDe(Eleve eleve) {
        if (eleve == null || eleve.getInscriptions() == null) {
            return "—";
        }
        return eleve
            .getInscriptions()
            .stream()
            .filter(inscription -> !inscription.isArchive())
            .map(Inscription::getAnneeScolaire)
            .filter(Objects::nonNull)
            .sorted(Comparator.reverseOrder())
            .findFirst()
            .orElse("—");
    }

    private String formatNote(double valeur) {
        return String.format(java.util.Locale.FRENCH, "%.2f", valeur);
    }

    private String montant(Double valeur) {
        if (valeur == null) {
            return "—";
        }
        return String.format(java.util.Locale.FRENCH, "%,.0f F", valeur);
    }

    private String appreciation(double moyenne) {
        if (moyenne >= 16) {
            return "Excellent";
        }
        if (moyenne >= 14) {
            return "Très bien";
        }
        if (moyenne >= 12) {
            return "Bien";
        }
        if (moyenne >= 10) {
            return "Passable";
        }
        return "Insuffisant";
    }

    private String texte(String valeur) {
        return valeur == null || valeur.isBlank() ? "—" : valeur;
    }
}
