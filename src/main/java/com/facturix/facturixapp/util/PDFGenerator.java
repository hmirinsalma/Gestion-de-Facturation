package com.facturix.facturixapp.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Générateur de PDF amélioré pour les factures et abonnements (iText 5)
 */
public class PDFGenerator {
    
    private static final String ENTREPRISE_NOM = "FACTURIX";
    private static final String ENTREPRISE_SLOGAN = "Votre partenaire de confiance pour tous vos services";
    private static final String ENTREPRISE_ADRESSE = "123 Rue de la Technologie, Casablanca, Maroc";
    private static final String ENTREPRISE_TEL = "+212 522-123-456";
    private static final String ENTREPRISE_EMAIL = "contact@facturix.ma";
    private static final String ENTREPRISE_SITE = "www.facturix.ma";

    // Couleurs professionnelles sobres
    private static final BaseColor COULEUR_PRIMAIRE = new BaseColor(45, 55, 72); // Gris foncé professionnel
    private static final BaseColor COULEUR_SECONDAIRE = new BaseColor(113, 128, 150); // Gris moyen
    private static final BaseColor COULEUR_ACCENT = new BaseColor(66, 153, 225); // Bleu discret
    private static final BaseColor COULEUR_GRIS_CLAIR = new BaseColor(247, 250, 252);
    private static final BaseColor COULEUR_GRIS_FONCE = new BaseColor(26, 32, 44);

    /**
     * Ajoute l'en-tête avec logo f.png en haut à gauche
     */
    private static void ajouterEnTeteModerne(Document document) throws DocumentException {
        // Container principal pour l'en-tête
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{1, 2}); // Logo à gauche, infos à droite
        headerTable.setSpacingAfter(25);

        // Colonne gauche - Logo f.png simple
        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setPadding(10);
        logoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        logoCell.setVerticalAlignment(Element.ALIGN_TOP);

        try {
            // Charger le logo f.png
            var logoUrl = PDFGenerator.class.getResource("/images/f.png");
            if (logoUrl != null) {
                com.itextpdf.text.Image logoImage = com.itextpdf.text.Image.getInstance(logoUrl);
                logoImage.scaleToFit(100, 50); // Taille plus petite pour haut à gauche
                logoImage.setAlignment(Element.ALIGN_LEFT);
                
                // Ajouter directement l'image sans paragraphe pour meilleur contrôle
                logoCell.addElement(logoImage);
            } else {
                // Fallback si f.png n'existe pas
                Font logoFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, COULEUR_PRIMAIRE);
                Paragraph logoText = new Paragraph("FACTURIX", logoFont);
                logoText.setAlignment(Element.ALIGN_LEFT);
                logoCell.addElement(logoText);
            }
        } catch (Exception e) {
            // Fallback en cas d'erreur
            Font logoFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, COULEUR_PRIMAIRE);
            Paragraph logoText = new Paragraph("FACTURIX", logoFont);
            logoText.setAlignment(Element.ALIGN_LEFT);
            logoCell.addElement(logoText);
        }

        headerTable.addCell(logoCell);

        // Colonne droite - Informations entreprise
        PdfPCell infoCell = new PdfPCell();
        infoCell.setBorder(Rectangle.NO_BORDER);
        infoCell.setPadding(15);
        infoCell.setBackgroundColor(BaseColor.WHITE);

        Font infoFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, COULEUR_GRIS_FONCE);
        Font infoBoldFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COULEUR_GRIS_FONCE);

        Paragraph adresse = new Paragraph();
        adresse.add(new Chunk("Adresse: ", infoBoldFont));
        adresse.add(new Chunk(ENTREPRISE_ADRESSE, infoFont));
        adresse.setAlignment(Element.ALIGN_RIGHT);
        infoCell.addElement(adresse);

        Paragraph telephone = new Paragraph();
        telephone.add(new Chunk("Téléphone: ", infoBoldFont));
        telephone.add(new Chunk(ENTREPRISE_TEL, infoFont));
        telephone.setSpacingBefore(3);
        telephone.setAlignment(Element.ALIGN_RIGHT);
        infoCell.addElement(telephone);

        Paragraph email = new Paragraph();
        email.add(new Chunk("Email: ", infoBoldFont));
        email.add(new Chunk(ENTREPRISE_EMAIL, infoFont));
        email.setSpacingBefore(3);
        email.setAlignment(Element.ALIGN_RIGHT);
        infoCell.addElement(email);

        headerTable.addCell(infoCell);
        document.add(headerTable);
    }

    /**
     * Ajoute un pied de page moderne
     */
    private static void ajouterPiedDePageModerne(Document document) throws DocumentException {
        // Ligne de séparation
        LineSeparator separator = new LineSeparator();
        separator.setLineColor(COULEUR_PRIMAIRE);
        separator.setLineWidth(2);
        document.add(new Chunk(separator));
        document.add(new Paragraph(" "));

        // Pied de page avec informations
        PdfPTable footerTable = new PdfPTable(3);
        footerTable.setWidthPercentage(100);
        footerTable.setWidths(new float[]{1, 1, 1});

        Font footerFont = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, COULEUR_GRIS_FONCE);
        Font footerBoldFont = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, COULEUR_PRIMAIRE);

        // Colonne 1 - Merci
        PdfPCell merciCell = new PdfPCell();
        merciCell.setBorder(Rectangle.NO_BORDER);
        merciCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        Paragraph merci = new Paragraph("Merci de votre confiance !", footerBoldFont);
        merciCell.addElement(merci);
        footerTable.addCell(merciCell);

        // Colonne 2 - Service client
        PdfPCell serviceCell = new PdfPCell();
        serviceCell.setBorder(Rectangle.NO_BORDER);
        serviceCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        Paragraph service = new Paragraph("Service client 24h/7j", footerFont);
        serviceCell.addElement(service);
        footerTable.addCell(serviceCell);

        // Colonne 3 - Date génération
        PdfPCell dateCell = new PdfPCell();
        dateCell.setBorder(Rectangle.NO_BORDER);
        dateCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph dateGen = new Paragraph("Généré le " + 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")), footerFont);
        dateCell.addElement(dateGen);
        footerTable.addCell(dateCell);

        document.add(footerTable);
    }

    /**
     * Génère un PDF de facture moderne et détaillé
     */
    public static boolean genererFacturePDF(String nomClient, String typeService, 
                                          double montant, String periode, 
                                          String numeroCompteur, String cheminFichier) {
        try {
            // Créer le répertoire s'il n'existe pas
            File fichier = new File(cheminFichier);
            File repertoire = fichier.getParentFile();
            if (repertoire != null && !repertoire.exists()) {
                repertoire.mkdirs();
            }

            // Créer le document PDF
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(cheminFichier));
            document.open();

            // Polices modernes
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 24, Font.BOLD, COULEUR_PRIMAIRE);
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, COULEUR_GRIS_FONCE);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, COULEUR_GRIS_FONCE);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, COULEUR_GRIS_FONCE);

            // En-tête moderne avec logo
            ajouterEnTeteModerne(document);

            // Titre de la facture simple et professionnel
            Paragraph titre = new Paragraph("FACTURE", 
                new Font(Font.FontFamily.HELVETICA, 24, Font.BOLD, COULEUR_GRIS_FONCE));
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(20);
            document.add(titre);

            // Informations client et facture
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1, 1});
            infoTable.setSpacingAfter(20);

            // Colonne gauche - Informations client
            PdfPCell clientInfoCell = new PdfPCell();
            clientInfoCell.setBorder(Rectangle.BOX);
            clientInfoCell.setBorderColor(COULEUR_PRIMAIRE);
            clientInfoCell.setBorderWidth(2);
            clientInfoCell.setPadding(15);
            clientInfoCell.setBackgroundColor(COULEUR_GRIS_CLAIR);

            Paragraph clientTitle = new Paragraph("INFORMATIONS CLIENT", headerFont);
            clientTitle.setSpacingAfter(10);
            clientInfoCell.addElement(clientTitle);

            Paragraph clientNom = new Paragraph();
            clientNom.add(new Chunk("Nom: ", boldFont));
            clientNom.add(new Chunk(nomClient, normalFont));
            clientInfoCell.addElement(clientNom);

            if (numeroCompteur != null && !numeroCompteur.isEmpty()) {
                Paragraph compteur = new Paragraph();
                compteur.add(new Chunk("N° Compteur: ", boldFont));
                compteur.add(new Chunk(numeroCompteur, normalFont));
                compteur.setSpacingBefore(5);
                clientInfoCell.addElement(compteur);
            }

            infoTable.addCell(clientInfoCell);

            // Colonne droite - Informations facture
            PdfPCell factureInfoCell = new PdfPCell();
            factureInfoCell.setBorder(Rectangle.BOX);
            factureInfoCell.setBorderColor(COULEUR_SECONDAIRE);
            factureInfoCell.setBorderWidth(2);
            factureInfoCell.setPadding(15);
            factureInfoCell.setBackgroundColor(COULEUR_GRIS_CLAIR);

            Paragraph factureTitle = new Paragraph("DÉTAILS FACTURE", headerFont);
            factureTitle.setSpacingAfter(10);
            factureInfoCell.addElement(factureTitle);

            Paragraph dateEmission = new Paragraph();
            dateEmission.add(new Chunk("Date d'émission: ", boldFont));
            dateEmission.add(new Chunk(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), normalFont));
            factureInfoCell.addElement(dateEmission);

            Paragraph periodeFacture = new Paragraph();
            periodeFacture.add(new Chunk("Période: ", boldFont));
            periodeFacture.add(new Chunk(periode, normalFont));
            periodeFacture.setSpacingBefore(5);
            factureInfoCell.addElement(periodeFacture);

            Paragraph serviceType = new Paragraph();
            serviceType.add(new Chunk("Service: ", boldFont));
            serviceType.add(new Chunk(typeService, normalFont));
            serviceType.setSpacingBefore(5);
            factureInfoCell.addElement(serviceType);

            infoTable.addCell(factureInfoCell);
            document.add(infoTable);

            // Section total avec style moderne
            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(100);
            totalTable.setWidths(new float[]{3, 1});
            totalTable.setSpacingAfter(20);

            PdfPCell emptyCell = new PdfPCell();
            emptyCell.setBorder(Rectangle.NO_BORDER);
            totalTable.addCell(emptyCell);

            PdfPCell grandTotalCell = new PdfPCell();
            grandTotalCell.setBorder(Rectangle.BOX);
            grandTotalCell.setBorderColor(COULEUR_SECONDAIRE);
            grandTotalCell.setBorderWidth(3);
            grandTotalCell.setPadding(15);
            grandTotalCell.setBackgroundColor(COULEUR_SECONDAIRE);

            Paragraph totalLabel = new Paragraph("TOTAL À PAYER", 
                new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.WHITE));
            totalLabel.setAlignment(Element.ALIGN_CENTER);
            grandTotalCell.addElement(totalLabel);

            Paragraph totalValue = new Paragraph(String.format("%.2f DH", montant), 
                new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, BaseColor.WHITE));
            totalValue.setAlignment(Element.ALIGN_CENTER);
            totalValue.setSpacingBefore(5);
            grandTotalCell.addElement(totalValue);

            totalTable.addCell(grandTotalCell);
            document.add(totalTable);

            // Pied de page moderne
            ajouterPiedDePageModerne(document);

            // Fermer le document
            document.close();
            return true;

        } catch (Exception e) {
            System.err.println("✗ Erreur génération PDF facture: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Génère un PDF d'abonnement téléphonique moderne et détaillé
     */
    public static boolean genererAbonnementPDF(String nomClient, String operateur, String forfait,
                                             double montantMensuel, String numeroTelephone,
                                             String dateDebut, String dateFin, String cheminFichier) {
        try {
            // Créer le répertoire s'il n'existe pas
            File fichier = new File(cheminFichier);
            File repertoire = fichier.getParentFile();
            if (repertoire != null && !repertoire.exists()) {
                repertoire.mkdirs();
            }

            // Créer le document PDF
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(cheminFichier));
            document.open();

            // Polices modernes
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, COULEUR_GRIS_FONCE);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, COULEUR_GRIS_FONCE);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, COULEUR_GRIS_FONCE);

            // En-tête moderne avec logo
            ajouterEnTeteModerne(document);

            // Titre du contrat avec style
            PdfPTable titleTable = new PdfPTable(1);
            titleTable.setWidthPercentage(100);
            titleTable.setSpacingAfter(20);

            PdfPCell titleCell = new PdfPCell();
            titleCell.setBorder(Rectangle.NO_BORDER);
            titleCell.setPadding(20);
            titleCell.setBackgroundColor(COULEUR_PRIMAIRE);
            
            Paragraph titre = new Paragraph("CONTRAT D'ABONNEMENT TÉLÉPHONIQUE", 
                new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, BaseColor.WHITE));
            titre.setAlignment(Element.ALIGN_CENTER);
            titleCell.addElement(titre);
            
            titleTable.addCell(titleCell);
            document.add(titleTable);

            // Informations client et abonnement
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1, 1});
            infoTable.setSpacingAfter(20);

            // Colonne gauche - Informations client
            PdfPCell clientInfoCell = new PdfPCell();
            clientInfoCell.setBorder(Rectangle.BOX);
            clientInfoCell.setBorderColor(COULEUR_PRIMAIRE);
            clientInfoCell.setBorderWidth(2);
            clientInfoCell.setPadding(15);
            clientInfoCell.setBackgroundColor(COULEUR_GRIS_CLAIR);

            Paragraph clientTitle = new Paragraph("INFORMATIONS CLIENT", headerFont);
            clientTitle.setSpacingAfter(15);
            clientInfoCell.addElement(clientTitle);

            Paragraph clientNom = new Paragraph();
            clientNom.add(new Chunk("Nom complet: ", boldFont));
            clientNom.add(new Chunk(nomClient, normalFont));
            clientInfoCell.addElement(clientNom);

            Paragraph telephone = new Paragraph();
            telephone.add(new Chunk("Numéro: ", boldFont));
            telephone.add(new Chunk(numeroTelephone, normalFont));
            telephone.setSpacingBefore(8);
            clientInfoCell.addElement(telephone);

            infoTable.addCell(clientInfoCell);

            // Colonne droite - Informations abonnement
            PdfPCell abonnementInfoCell = new PdfPCell();
            abonnementInfoCell.setBorder(Rectangle.BOX);
            abonnementInfoCell.setBorderColor(COULEUR_SECONDAIRE);
            abonnementInfoCell.setBorderWidth(2);
            abonnementInfoCell.setPadding(15);
            abonnementInfoCell.setBackgroundColor(COULEUR_GRIS_CLAIR);

            Paragraph abonnementTitle = new Paragraph("DÉTAILS ABONNEMENT", headerFont);
            abonnementTitle.setSpacingAfter(15);
            abonnementInfoCell.addElement(abonnementTitle);

            Paragraph operateurInfo = new Paragraph();
            operateurInfo.add(new Chunk("Opérateur: ", boldFont));
            operateurInfo.add(new Chunk(operateur, normalFont));
            abonnementInfoCell.addElement(operateurInfo);

            Paragraph forfaitInfo = new Paragraph();
            forfaitInfo.add(new Chunk("Forfait: ", boldFont));
            forfaitInfo.add(new Chunk(forfait, normalFont));
            forfaitInfo.setSpacingBefore(8);
            abonnementInfoCell.addElement(forfaitInfo);

            Paragraph montantInfo = new Paragraph();
            montantInfo.add(new Chunk("Montant: ", boldFont));
            montantInfo.add(new Chunk(String.format("%.2f DH/mois", montantMensuel), 
                new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, COULEUR_SECONDAIRE)));
            montantInfo.setSpacingBefore(8);
            abonnementInfoCell.addElement(montantInfo);

            infoTable.addCell(abonnementInfoCell);
            document.add(infoTable);

            // Statut du contrat
            PdfPTable statutTable = new PdfPTable(1);
            statutTable.setWidthPercentage(100);
            statutTable.setSpacingAfter(20);

            PdfPCell statutCell = new PdfPCell();
            statutCell.setBorder(Rectangle.BOX);
            statutCell.setBorderColor(COULEUR_SECONDAIRE);
            statutCell.setBorderWidth(3);
            statutCell.setPadding(20);
            statutCell.setBackgroundColor(COULEUR_SECONDAIRE);

            Paragraph statutValue = new Paragraph("STATUT: ACTIF", 
                new Font(Font.FontFamily.HELVETICA, 24, Font.BOLD, BaseColor.WHITE));
            statutValue.setAlignment(Element.ALIGN_CENTER);
            statutCell.addElement(statutValue);

            statutTable.addCell(statutCell);
            document.add(statutTable);

            // Pied de page moderne
            ajouterPiedDePageModerne(document);

            // Fermer le document
            document.close();
            return true;

        } catch (Exception e) {
            System.err.println("✗ Erreur génération PDF abonnement: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}