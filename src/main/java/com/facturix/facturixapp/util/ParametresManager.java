package com.facturix.facturixapp.util;

import java.io.*;
import java.util.Properties;

/**
 * Gestionnaire des paramètres de l'application
 * Stockage dans un fichier properties
 */
public class ParametresManager {
    private static ParametresManager instance;
    private Properties properties;
    private final String FICHIER_PARAMETRES = System.getProperty("user.home") + File.separator + ".facturix" + File.separator + "config.properties";

    private ParametresManager() {
        properties = new Properties();
        creerDossierConfig();
        chargerParametres();
    }

    public static ParametresManager getInstance() {
        if (instance == null) {
            instance = new ParametresManager();
        }
        return instance;
    }

    private void creerDossierConfig() {
        File dossier = new File(System.getProperty("user.home") + File.separator + ".facturix");
        if (!dossier.exists()) {
            dossier.mkdirs();
        }
    }

    private void chargerParametres() {
        File fichier = new File(FICHIER_PARAMETRES);

        if (fichier.exists()) {
            try (FileInputStream fis = new FileInputStream(fichier)) {
                properties.load(fis);
            } catch (IOException e) {
                System.err.println("✗ Erreur chargement paramètres: " + e.getMessage());
                initialiserParametresParDefaut();
            }
        } else {
            initialiserParametresParDefaut();
            sauvegarderParametres();
        }
    }

    private void initialiserParametresParDefaut() {
        // Identifiants de connexion
        properties.setProperty("login.email", "admin@gmail.com");
        properties.setProperty("login.password", "1234");
        
        // Profil administrateur
        properties.setProperty("admin.nom", "Administrateur");
        properties.setProperty("admin.email", "admin@facturix.ma");
        properties.setProperty("admin.telephone", "+212 6XX-XXXXXX");

        // Informations entreprise
        properties.setProperty("entreprise.nom", "Facturix - Point de Service");
        properties.setProperty("entreprise.adresse", "123 Rue Mohammed V, Casablanca");
        properties.setProperty("entreprise.telephone", "+212 5XX-XXXXXX");
        properties.setProperty("entreprise.email", "contact@facturix.ma");
        properties.setProperty("entreprise.siteweb", "www.facturix.ma");

        // Notifications
        properties.setProperty("notification.jours.expiration", "7");
        properties.setProperty("notification.factures.retard", "true");
        properties.setProperty("notification.nouveaux.paiements", "true");
        properties.setProperty("notification.email", "admin@facturix.ma");
        properties.setProperty("notification.resume.quotidien", "true");

        // Paramètres financiers
        properties.setProperty("finance.commission.defaut", "2.0");
        properties.setProperty("finance.tva", "20.0");
        properties.setProperty("finance.devise", "DH");
    }

    public void sauvegarderParametres() {
        try (FileOutputStream fos = new FileOutputStream(FICHIER_PARAMETRES)) {
            properties.store(fos, "Parametres Facturix - " + new java.util.Date());
            System.out.println("✓ Paramètres sauvegardés dans: " + FICHIER_PARAMETRES);
            
            // Debug: afficher les identifiants sauvegardés
            System.out.println("✓ Email sauvegardé: " + properties.getProperty("login.email"));
            System.out.println("✓ Mot de passe sauvegardé: " + (properties.getProperty("login.password") != null ? "***" : "null"));
        } catch (IOException e) {
            System.err.println("✗ Erreur sauvegarde paramètres: " + e.getMessage());
        }
    }

    // GETTERS
    public String getParametre(String cle) {
        return properties.getProperty(cle, "");
    }

    public String getParametre(String cle, String valeurParDefaut) {
        return properties.getProperty(cle, valeurParDefaut);
    }

    public int getParametreInt(String cle, int valeurParDefaut) {
        try {
            return Integer.parseInt(properties.getProperty(cle, String.valueOf(valeurParDefaut)));
        } catch (NumberFormatException e) {
            return valeurParDefaut;
        }
    }

    public double getParametreDouble(String cle, double valeurParDefaut) {
        try {
            return Double.parseDouble(properties.getProperty(cle, String.valueOf(valeurParDefaut)));
        } catch (NumberFormatException e) {
            return valeurParDefaut;
        }
    }

    public boolean getParametreBoolean(String cle, boolean valeurParDefaut) {
        return Boolean.parseBoolean(properties.getProperty(cle, String.valueOf(valeurParDefaut)));
    }

    // SETTERS
    public void setParametre(String cle, String valeur) {
        properties.setProperty(cle, valeur);
    }

    public void setParametre(String cle, int valeur) {
        properties.setProperty(cle, String.valueOf(valeur));
    }

    public void setParametre(String cle, double valeur) {
        properties.setProperty(cle, String.valueOf(valeur));
    }

    public void setParametre(String cle, boolean valeur) {
        properties.setProperty(cle, String.valueOf(valeur));
    }

    public void reinitialiserParametres() {
        properties.clear();
        initialiserParametresParDefaut();
        sauvegarderParametres();
    }
}