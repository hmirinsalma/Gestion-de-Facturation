package com.facturix.facturixapp.controller;

import com.facturix.facturixapp.util.ParametresManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller pour la page Paramètres
 */
public class ParametresController implements Initializable {

    // PROFIL ADMINISTRATEUR
    @FXML private TextField adminNomField;
    @FXML private TextField adminEmailField;
    @FXML private TextField adminTelephoneField;

    // SÉCURITÉ ET CONNEXION
    @FXML private TextField loginEmailField;
    @FXML private PasswordField nouveauMotDePasseField;
    @FXML private PasswordField confirmerMotDePasseField;

    // INFORMATIONS ENTREPRISE
    @FXML private TextField entrepriseNomField;
    @FXML private TextField entrepriseAdresseField;
    @FXML private TextField entrepriseTelephoneField;
    @FXML private TextField entrepriseEmailField;
    @FXML private TextField entrepriseSitewebField;

    private ParametresManager parametresManager;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        parametresManager = ParametresManager.getInstance();

        initialiserComposants();
        chargerParametres();
    }

    private void initialiserComposants() {
        // Plus de composants financiers à initialiser
    }

    private void chargerParametres() {
        // Profil administrateur
        adminNomField.setText(parametresManager.getParametre("admin.nom"));
        adminEmailField.setText(parametresManager.getParametre("admin.email"));
        adminTelephoneField.setText(parametresManager.getParametre("admin.telephone"));

        // Sécurité et connexion
        loginEmailField.setText(parametresManager.getParametre("login.email", "admin@gmail.com"));
        // Les mots de passe ne sont pas chargés pour des raisons de sécurité

        // Informations entreprise
        entrepriseNomField.setText(parametresManager.getParametre("entreprise.nom"));
        entrepriseAdresseField.setText(parametresManager.getParametre("entreprise.adresse"));
        entrepriseTelephoneField.setText(parametresManager.getParametre("entreprise.telephone"));
        entrepriseEmailField.setText(parametresManager.getParametre("entreprise.email"));
        entrepriseSitewebField.setText(parametresManager.getParametre("entreprise.siteweb"));
    }

    @FXML
    private void enregistrerParametres() {
        try {
            // Profil administrateur
            parametresManager.setParametre("admin.nom", adminNomField.getText());
            parametresManager.setParametre("admin.email", adminEmailField.getText());
            parametresManager.setParametre("admin.telephone", adminTelephoneField.getText());

            // Sécurité et connexion
            if (!loginEmailField.getText().trim().isEmpty()) {
                parametresManager.setParametre("login.email", loginEmailField.getText().trim());
                System.out.println("✓ Email de connexion mis à jour: " + loginEmailField.getText().trim());
            }

            // Vérification et mise à jour du mot de passe
            String nouveauMdp = nouveauMotDePasseField.getText();
            String confirmerMdp = confirmerMotDePasseField.getText();
            
            if (!nouveauMdp.isEmpty() || !confirmerMdp.isEmpty()) {
                if (!nouveauMdp.equals(confirmerMdp)) {
                    afficherErreur("Erreur", "Les mots de passe ne correspondent pas !");
                    return;
                }
                if (nouveauMdp.length() < 4) {
                    afficherErreur("Erreur", "Le mot de passe doit contenir au moins 4 caractères !");
                    return;
                }
                parametresManager.setParametre("login.password", nouveauMdp);
                System.out.println("✓ Mot de passe mis à jour");
                
                // Vider les champs après sauvegarde
                nouveauMotDePasseField.clear();
                confirmerMotDePasseField.clear();
            }

            // Informations entreprise
            parametresManager.setParametre("entreprise.nom", entrepriseNomField.getText());
            parametresManager.setParametre("entreprise.adresse", entrepriseAdresseField.getText());
            parametresManager.setParametre("entreprise.telephone", entrepriseTelephoneField.getText());
            parametresManager.setParametre("entreprise.email", entrepriseEmailField.getText());
            parametresManager.setParametre("entreprise.siteweb", entrepriseSitewebField.getText());

            // Sauvegarder
            parametresManager.sauvegarderParametres();
            System.out.println("✓ Tous les paramètres sauvegardés");

            afficherSucces("Paramètres enregistrés avec succès !");

        } catch (Exception e) {
            afficherErreur("Erreur", "Impossible d'enregistrer les paramètres: " + e.getMessage());
        }
    }

    @FXML
    private void annulerModifications() {
        chargerParametres();
        afficherInfo("Modifications annulées", "Les paramètres ont été rechargés");
    }

    @FXML
    private void reinitialiserParametres() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Réinitialiser tous les paramètres");
        confirmation.setContentText("Êtes-vous sûr de vouloir réinitialiser tous les paramètres aux valeurs par défaut ?");

        Optional<ButtonType> resultat = confirmation.showAndWait();
        if (resultat.isPresent() && resultat.get() == ButtonType.OK) {
            parametresManager.reinitialiserParametres();
            chargerParametres();
            afficherSucces("Paramètres réinitialisés aux valeurs par défaut");
        }
    }

    private void afficherSucces(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void afficherInfo(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}