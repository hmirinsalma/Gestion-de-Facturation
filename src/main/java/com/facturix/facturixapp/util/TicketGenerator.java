package com.facturix.facturixapp.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Générateur de tickets de recharge (format petit ticket)
 */
public class TicketGenerator {
    
    // Couleurs pour le ticket
    private static final BaseColor COULEUR_PRIMAIRE = new BaseColor(45, 55, 72);
    private static final BaseColor COULEUR_ACCENT = new BaseColor(66, 153, 225);
    private static final BaseColor COULEUR_GRIS = new BaseColor(113, 128, 150);

    /**
     * Génère un petit ticket de recharge tramway/bus (format compact)
     */
    public static boolean genererTicketTramway(String nomClient, String typeRecharge, 
                                             double montant, String numeroCarte, 
                                             String reference, String cheminFichier) {
        try {
            // Créer le répertoire s'il n'existe pas
            File fichier = new File(cheminFichier);
            File repertoire = fichier.getParentFile();
            if (repertoire != null && !repertoire.exists()) {
                repertoire.mkdirs();
            }

            // Document format PETIT TICKET (80mm x 120mm environ)
            Rectangle ticketSize = new Rectangle(226, 340); // 80x120mm en points
            Document document = new Document(ticketSize, 10, 10, 10, 10); // Marges réduites
            PdfWriter.getInstance(document, new FileOutputStream(cheminFichier));
            document.open();

            // Polices pour petit ticket
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COULEUR_PRIMAIRE);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, BaseColor.BLACK);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD, BaseColor.BLACK);
            Font bigFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, COULEUR_ACCENT);

            // Logo très petit
            ajouterLogoTicketPetit(document);

            // Titre compact
            Paragraph titre = new Paragraph("RECHARGE TRAMWAY/BUS", titleFont);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(5);
            document.add(titre);

            // Ligne de séparation fine
            ajouterLigneSeparationPetite(document);

            // Client (compact)
            document.add(new Paragraph("CLIENT: " + nomClient, boldFont));
            document.add(new Paragraph(" ", normalFont)); // Petit espacement

            // Numéro de carte si disponible
            if (numeroCarte != null && !numeroCarte.isEmpty()) {
                document.add(new Paragraph("CARTE: " + numeroCarte, normalFont));
                document.add(new Paragraph(" ", normalFont));
            }

            // Référence
            document.add(new Paragraph("REF: " + reference, normalFont));
            document.add(new Paragraph(" ", normalFont));

            // Ligne de séparation
            ajouterLigneSeparationPetite(document);

            // Montant en évidence
            Paragraph montantValue = new Paragraph(String.format("%.2f DH", montant), bigFont);
            montantValue.setAlignment(Element.ALIGN_CENTER);
            montantValue.setSpacingAfter(5);
            document.add(montantValue);

            // Date et heure compacte
            ajouterLigneSeparationPetite(document);
            String dateHeure = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            Paragraph date = new Paragraph(dateHeure, normalFont);
            date.setAlignment(Element.ALIGN_CENTER);
            document.add(date);

            // Message de fin compact
            Paragraph merci = new Paragraph("Merci!", normalFont);
            merci.setAlignment(Element.ALIGN_CENTER);
            merci.setSpacingBefore(3);
            document.add(merci);

            document.close();
            return true;

        } catch (Exception e) {
            System.err.println("✗ Erreur génération ticket tramway: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Génère un petit ticket de recharge téléphone (format compact)
     */
    public static boolean genererTicketTelephone(String nomClient, String operateur, 
                                               double montant, String numeroTelephone, 
                                               String reference, String cheminFichier) {
        try {
            // Créer le répertoire s'il n'existe pas
            File fichier = new File(cheminFichier);
            File repertoire = fichier.getParentFile();
            if (repertoire != null && !repertoire.exists()) {
                repertoire.mkdirs();
            }

            // Document format PETIT TICKET (80mm x 120mm environ)
            Rectangle ticketSize = new Rectangle(226, 340); // 80x120mm en points
            Document document = new Document(ticketSize, 10, 10, 10, 10); // Marges réduites
            PdfWriter.getInstance(document, new FileOutputStream(cheminFichier));
            document.open();

            // Polices pour petit ticket
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COULEUR_PRIMAIRE);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, BaseColor.BLACK);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD, BaseColor.BLACK);
            Font bigFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, COULEUR_ACCENT);

            // Logo très petit
            ajouterLogoTicketPetit(document);

            // Titre compact
            Paragraph titre = new Paragraph("RECHARGE TELEPHONE", titleFont);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(5);
            document.add(titre);

            // Ligne de séparation fine
            ajouterLigneSeparationPetite(document);

            // Client (compact)
            document.add(new Paragraph("CLIENT: " + nomClient, boldFont));
            document.add(new Paragraph(" ", normalFont)); // Petit espacement

            // Opérateur
            document.add(new Paragraph("OPERATEUR: " + operateur, normalFont));
            document.add(new Paragraph(" ", normalFont));

            // Numéro de téléphone
            document.add(new Paragraph("NUMERO: " + numeroTelephone, normalFont));
            document.add(new Paragraph(" ", normalFont));

            // Référence
            document.add(new Paragraph("REF: " + reference, normalFont));
            document.add(new Paragraph(" ", normalFont));

            // Ligne de séparation
            ajouterLigneSeparationPetite(document);

            // Montant en évidence
            Paragraph montantValue = new Paragraph(String.format("%.2f DH", montant), bigFont);
            montantValue.setAlignment(Element.ALIGN_CENTER);
            montantValue.setSpacingAfter(5);
            document.add(montantValue);

            // Date et heure compacte
            ajouterLigneSeparationPetite(document);
            String dateHeure = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            Paragraph date = new Paragraph(dateHeure, normalFont);
            date.setAlignment(Element.ALIGN_CENTER);
            document.add(date);

            // Message de fin compact
            Paragraph merci = new Paragraph("Merci!", normalFont);
            merci.setAlignment(Element.ALIGN_CENTER);
            merci.setSpacingBefore(3);
            document.add(merci);

            document.close();
            return true;

        } catch (Exception e) {
            System.err.println("✗ Erreur génération ticket téléphone: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Ajoute le logo f.png en haut du ticket (version compacte)
     */
    private static void ajouterLogoTicketPetit(Document document) throws DocumentException {
        try {
            var logoUrl = TicketGenerator.class.getResource("/images/f.png");
            if (logoUrl != null) {
                com.itextpdf.text.Image logoImage = com.itextpdf.text.Image.getInstance(logoUrl);
                logoImage.scaleToFit(30, 15); // Très petit logo pour ticket compact
                logoImage.setAlignment(Element.ALIGN_CENTER);
                
                Paragraph logoContainer = new Paragraph();
                logoContainer.setAlignment(Element.ALIGN_CENTER);
                logoContainer.add(logoImage);
                logoContainer.setSpacingAfter(3);
                document.add(logoContainer);
                
            } else {
                // Fallback texte compact
                Font logoFont = new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD, COULEUR_PRIMAIRE);
                Paragraph logoText = new Paragraph("FACTURIX", logoFont);
                logoText.setAlignment(Element.ALIGN_CENTER);
                logoText.setSpacingAfter(3);
                document.add(logoText);
            }
        } catch (Exception e) {
            // Fallback en cas d'erreur
            Font logoFont = new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD, COULEUR_PRIMAIRE);
            Paragraph logoText = new Paragraph("FACTURIX", logoFont);
            logoText.setAlignment(Element.ALIGN_CENTER);
            logoText.setSpacingAfter(3);
            document.add(logoText);
        }
    }

    /**
     * Ajoute une ligne de séparation fine pour ticket compact
     */
    private static void ajouterLigneSeparationPetite(Document document) throws DocumentException {
        Paragraph ligne = new Paragraph("--------------------", 
            new Font(Font.FontFamily.HELVETICA, 6, Font.NORMAL, COULEUR_GRIS));
        ligne.setAlignment(Element.ALIGN_CENTER);
        ligne.setSpacingAfter(2);
        ligne.setSpacingBefore(2);
        document.add(ligne);
    }

    /**
     * Ajoute le logo f.png en haut du ticket
     */
    private static void ajouterLogoTicket(Document document) throws DocumentException {
        try {
            var logoUrl = TicketGenerator.class.getResource("/images/f.png");
            if (logoUrl != null) {
                com.itextpdf.text.Image logoImage = com.itextpdf.text.Image.getInstance(logoUrl);
                logoImage.scaleToFit(60, 30); // Petit logo pour ticket
                logoImage.setAlignment(Element.ALIGN_CENTER);
                
                Paragraph logoContainer = new Paragraph();
                logoContainer.setAlignment(Element.ALIGN_CENTER);
                logoContainer.add(logoImage);
                logoContainer.setSpacingAfter(8);
                document.add(logoContainer);
                
            } else {
                // Fallback texte
                Font logoFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COULEUR_PRIMAIRE);
                Paragraph logoText = new Paragraph("FACTURIX", logoFont);
                logoText.setAlignment(Element.ALIGN_CENTER);
                logoText.setSpacingAfter(8);
                document.add(logoText);
            }
        } catch (Exception e) {
            // Fallback en cas d'erreur
            Font logoFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COULEUR_PRIMAIRE);
            Paragraph logoText = new Paragraph("FACTURIX", logoFont);
            logoText.setAlignment(Element.ALIGN_CENTER);
            logoText.setSpacingAfter(8);
            document.add(logoText);
        }
    }

    /**
     * Ajoute une ligne de séparation
     */
    private static void ajouterLigneSeparation(Document document) throws DocumentException {
        Paragraph ligne = new Paragraph("--------------------------------", 
            new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, COULEUR_GRIS));
        ligne.setAlignment(Element.ALIGN_CENTER);
        ligne.setSpacingAfter(5);
        ligne.setSpacingBefore(5);
        document.add(ligne);
    }
}