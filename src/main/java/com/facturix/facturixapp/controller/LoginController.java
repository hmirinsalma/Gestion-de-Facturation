package com.facturix.facturixapp.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import com.facturix.facturixapp.MainApp;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField emailField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Label errorLabel;

    private static final String ADMIN_EMAIL = "admin@gmail.com";
    private static final String ADMIN_PASSWORD = "1234";

    @FXML
    private void initialize() {
        // Focus sur le champ email au démarrage
        emailField.requestFocus();
        
        // Permettre la connexion avec Entrée
        emailField.setOnAction(e -> handleLogin());
        passwordField.setOnAction(e -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        // Vérification des identifiants
        if (email.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        if (!email.equals(ADMIN_EMAIL) || !password.equals(ADMIN_PASSWORD)) {
            showError("Email ou mot de passe incorrect");
            clearFields();
            return;
        }

        // Connexion réussie - ouvrir l'application principale
        try {
            Stage currentStage = (Stage) emailField.getScene().getWindow();
            
            // Créer une nouvelle instance de MainApp
            MainApp mainApp = new MainApp();
            Stage mainStage = new Stage();
            mainApp.start(mainStage);
            
            // Fermer la fenêtre de login
            currentStage.close();
            
        } catch (Exception e) {
            showError("Erreur lors de l'ouverture de l'application");
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        
        // Masquer l'erreur après 3 secondes
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                javafx.application.Platform.runLater(() -> errorLabel.setVisible(false));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void clearFields() {
        passwordField.clear();
        emailField.requestFocus();
    }
}