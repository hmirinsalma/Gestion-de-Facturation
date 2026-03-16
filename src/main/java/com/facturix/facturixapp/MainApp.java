package com.facturix.facturixapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.*;
import javafx.stage.Screen;
import javafx.stage.Stage;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;

import java.io.IOException;

/**
 * Application principale Facturix
 * Gère l'interface utilisateur après connexion
 * 
 * @author Équipe Facturix
 * @version 1.0
 */
public class MainApp extends Application {

    // Variables principales
    private BorderPane layoutPrincipal;
    private Stage fenetrePrincipale;
    private Scene sceneLogin;
    private Scene sceneApp;
    
    // Identifiants pour la connexion (chargés depuis les paramètres)
    private String EMAIL_ADMIN;
    private String MOT_DE_PASSE_ADMIN;

    @Override
    public void start(Stage stage) throws IOException {
        this.fenetrePrincipale = stage;
        
        // Charger les identifiants depuis les paramètres
        chargerIdentifiants();
        
        // Création de l'écran de connexion
        creerEcranLogin();
        
        // Configuration de la fenêtre AVANT de l'afficher
        fenetrePrincipale.setTitle("Facturix - Connexion");
        fenetrePrincipale.setResizable(true);
        
        // CONFIGURATION PLEIN ÉCRAN DÈS LE DÉMARRAGE
        try {
            javafx.stage.Screen screen = javafx.stage.Screen.getPrimary();
            javafx.geometry.Rectangle2D bounds = screen.getVisualBounds();
            
            // Définir la taille maximale de l'écran
            fenetrePrincipale.setWidth(bounds.getWidth());
            fenetrePrincipale.setHeight(bounds.getHeight());
            fenetrePrincipale.setX(bounds.getMinX());
            fenetrePrincipale.setY(bounds.getMinY());
            
            // Maximiser immédiatement
            fenetrePrincipale.setMaximized(true);
        } catch (Exception e) {
            // Fallback : taille fixe optimale et maximisation
            fenetrePrincipale.setWidth(1600);
            fenetrePrincipale.setHeight(1000);
            fenetrePrincipale.centerOnScreen();
            fenetrePrincipale.setMaximized(true);
        }
        
        // Définir la scène APRÈS avoir configuré la taille
        fenetrePrincipale.setScene(sceneLogin);
        
        // Afficher la fenêtre déjà maximisée
        fenetrePrincipale.show();
    }
    

    private void chargerIdentifiants() {
        try {
            com.facturix.facturixapp.util.ParametresManager parametres = 
                com.facturix.facturixapp.util.ParametresManager.getInstance();
            
            EMAIL_ADMIN = parametres.getParametre("login.email", "admin@gmail.com");
            MOT_DE_PASSE_ADMIN = parametres.getParametre("login.password", "1234");
            
            System.out.println("✓ Identifiants chargés - Email: " + EMAIL_ADMIN);
        } catch (Exception e) {
            System.err.println("✗ Erreur chargement identifiants, utilisation des valeurs par défaut");
            EMAIL_ADMIN = "admin@gmail.com";
            MOT_DE_PASSE_ADMIN = "1234";
        }
    }

    private void creerEcranLogin() {
        // Container principal avec StackPane pour superposer les éléments
        javafx.scene.layout.StackPane loginRoot = new javafx.scene.layout.StackPane();
        
        // Fond coloré moderne compatible JavaFX
        loginRoot.setStyle("-fx-background-color: #667eea;");
        
        // Essayer de charger l'image de fond
        try {
            var imageUrl = getClass().getResource("/images/salut.jpg");
            if (imageUrl != null) {
                // Créer un style CSS avec l'image de fond + overlay sombre
                String imageStyle = "-fx-background-image: url('" + imageUrl.toExternalForm() + "'); " +
                                   "-fx-background-size: cover; " +
                                   "-fx-background-position: center; " +
                                   "-fx-background-repeat: no-repeat;";
                loginRoot.setStyle(imageStyle);
                
                // Ajouter un overlay sombre par-dessus l'image
                javafx.scene.layout.Pane darkOverlay = new javafx.scene.layout.Pane();
                darkOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);"); // Overlay sombre
                loginRoot.getChildren().add(darkOverlay);
            } else {
            }
        } catch (Exception e) {
        }
        
        // Container pour le formulaire de login - CARREAU PARFAIT
        VBox containerLogin = new VBox();
        containerLogin.setAlignment(Pos.CENTER);
        containerLogin.setMaxWidth(350);  // Largeur CARREAU
        containerLogin.setMaxHeight(350); // Hauteur ÉGALE = CARREAU PARFAIT
        containerLogin.setMinWidth(350);  // Forcer la largeur
        containerLogin.setMinHeight(350); // Forcer la hauteur
        containerLogin.setPadding(new Insets(15));  // Padding équilibré
        containerLogin.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.15); " +
            "-fx-background-radius: 15; " +  // Coins arrondis
            "-fx-border-color: rgba(255, 255, 255, 0.3); " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 15;"
        );
        
        // S'assurer que le container reste centré
        javafx.scene.layout.StackPane.setAlignment(containerLogin, Pos.CENTER);
        
        // En-tête avec logo et titre - SIMPLIFIÉ
        VBox enTete = new VBox(4);  // Espacement réduit
        enTete.setAlignment(Pos.CENTER);
        
        Label logo = new Label("FACTURIX");
        logo.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; " +  // Taille réduite
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 2, 0, 1, 1);");
        
        enTete.getChildren().add(logo);
        
        // Formulaire de connexion - COMPACT
        VBox formBox = new VBox(8);  // Espacement réduit
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(8, 15, 8, 15));  // Padding réduit
        
        // Champ email - SIMPLIFIÉ
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setStyle("-fx-background-color: rgba(255, 255, 255, 0.9); -fx-background-radius: 4; " +
                           "-fx-border-color: rgba(255, 255, 255, 0.5); -fx-border-radius: 4; -fx-border-width: 1; " +
                           "-fx-padding: 6 8; -fx-font-size: 11px; -fx-pref-width: 160; -fx-text-fill: #2d3748;");  // Plus petit
        
        // Champ mot de passe - SIMPLIFIÉ
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        passwordField.setStyle("-fx-background-color: rgba(255, 255, 255, 0.9); -fx-background-radius: 4; " +
                              "-fx-border-color: rgba(255, 255, 255, 0.5); -fx-border-radius: 4; -fx-border-width: 1; " +
                              "-fx-padding: 6 8; -fx-font-size: 11px; -fx-pref-width: 160; -fx-text-fill: #2d3748;");  // Plus petit
        
        // Bouton de connexion - COMPACT
        Button loginButton = new Button("Connexion");
        loginButton.setStyle("-fx-background-color: rgba(66, 153, 225, 0.9); " +
                            "-fx-background-radius: 4; -fx-text-fill: white; -fx-font-size: 11px; " +
                            "-fx-font-weight: 600; -fx-padding: 6 15; -fx-pref-width: 160; -fx-cursor: hand; " +
                            "-fx-border-color: rgba(255, 255, 255, 0.3); -fx-border-width: 1; -fx-border-radius: 4;");
        
        // Message d'erreur - COMPACT
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #ff6b6b; -fx-font-size: 10px; -fx-font-weight: 600; " +
                           "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 2, 0, 1, 1);");
        errorLabel.setVisible(false);
        
        formBox.getChildren().addAll(emailField, passwordField, loginButton, errorLabel);
        
        // Assembler le container de login - COMPACT
        VBox.setMargin(enTete, new Insets(0, 0, 10, 0));  // Marge réduite
        containerLogin.getChildren().addAll(enTete, formBox);
        
        // Assembler tout : juste le formulaire (pas d'overlay pour voir l'arrière-plan)
        loginRoot.getChildren().add(containerLogin);
        
        // Créer la scène de login qui s'adapte à la taille de fenêtre
        sceneLogin = new Scene(loginRoot); // Pas de taille fixe, s'adapte à la fenêtre
        
        // Ajouter le CSS à la scène de login aussi
        try {
            var cssUrl = getClass().getResource("/css/style.css");
            if (cssUrl != null) {
                sceneLogin.getStylesheets().add(cssUrl.toExternalForm());
            } else {
            }
        } catch (Exception cssError) {
        }
        
        // Gestion des événements de connexion
        emailField.requestFocus();
        emailField.setOnAction(e -> handleLogin(emailField, passwordField, errorLabel));
        passwordField.setOnAction(e -> handleLogin(emailField, passwordField, errorLabel));
        loginButton.setOnAction(e -> handleLogin(emailField, passwordField, errorLabel));
    }
    
    private void handleLogin(TextField emailField, PasswordField passwordField, Label errorLabel) {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        // Vérification des identifiants
        if (email.isEmpty() || password.isEmpty()) {
            showError(errorLabel, "Veuillez remplir tous les champs");
            return;
        }

        if (!email.equals(EMAIL_ADMIN) || !password.equals(MOT_DE_PASSE_ADMIN)) {
            showError(errorLabel, "Email ou mot de passe incorrect");
            passwordField.clear();
            emailField.requestFocus();
            return;
        }

        // Connexion réussie - ouvrir l'application principale
        ouvrirApplicationPrincipale();
    }
    
    private void showError(Label errorLabel, String message) {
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
    
    private void ouvrirApplicationPrincipale() {
        try {
            // Créer l'interface principale
            layoutPrincipal = new BorderPane();
            VBox menuLateral = creerMenuLateral();
            
            // Envelopper le menu dans un ScrollPane AMÉLIORÉ pour permettre le défilement
            ScrollPane scrollMenu = new ScrollPane(menuLateral);
            scrollMenu.setFitToWidth(true);
            scrollMenu.setFitToHeight(false); // IMPORTANT: Ne pas forcer la hauteur
            scrollMenu.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // Pas de scroll horizontal
            scrollMenu.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED); // Scroll vertical si nécessaire
            scrollMenu.setStyle("-fx-background: #2b426bff; -fx-background-color: #4a5568;");
            
            // Configuration avancée du ScrollPane pour un meilleur fonctionnement
            scrollMenu.setPannable(true); // Permettre le défilement tactile
            scrollMenu.setVmax(1.0);
            scrollMenu.setVmin(0.0);
            scrollMenu.setVvalue(0.0);
            
            // Forcer la largeur du menu pour éviter les problèmes de layout
            scrollMenu.setPrefWidth(240);  // Taille normale du sidebar
            scrollMenu.setMinWidth(240);
            scrollMenu.setMaxWidth(240);
            
            layoutPrincipal.setLeft(scrollMenu);
            
            // Essayer de charger la page clients, sinon créer une page par défaut
            try {
                var clientsUrl = getClass().getResource("/fxml/clients.fxml");
                if (clientsUrl != null) {
                    FXMLLoader loader = new FXMLLoader(clientsUrl);
                    javafx.scene.Parent vue = loader.load();
                    layoutPrincipal.setCenter(vue);
                } else {
                    creerPageParDefaut();
                }
            } catch (Exception fxmlError) {
                creerPageParDefaut();
            }
            
            // Créer la scène principale avec une taille adaptative
            sceneApp = new Scene(layoutPrincipal);
            
            // Ajouter le CSS si disponible
            try {
                var cssUrl = getClass().getResource("/css/style.css");
                if (cssUrl != null) {
                    sceneApp.getStylesheets().add(cssUrl.toExternalForm());
                } else {
                }
            } catch (Exception cssError) {
            }
            
            // Changer vers l'application principale
            fenetrePrincipale.setTitle("Facturix - Système de Gestion Client & Services");
            fenetrePrincipale.setScene(sceneApp);
            fenetrePrincipale.setResizable(true);
            
            // Forcer le redimensionnement correct après changement de scène
            javafx.application.Platform.runLater(() -> {
                javafx.application.Platform.runLater(() -> {
                    try {
                        javafx.stage.Screen screen = javafx.stage.Screen.getPrimary();
                        javafx.geometry.Rectangle2D bounds = screen.getVisualBounds();
                        
                        // IMMÉDIATEMENT redimensionner pour occuper la majeure partie de l'écran
                        double largeur = bounds.getWidth() * 0.95;
                        double hauteur = bounds.getHeight() * 0.90;
                        
                        fenetrePrincipale.setWidth(largeur);
                        fenetrePrincipale.setHeight(hauteur);
                        fenetrePrincipale.centerOnScreen();
                        fenetrePrincipale.setMaximized(true);
                    } catch (Exception e) {
                        // Fallback: forcer une grande taille
                        fenetrePrincipale.setWidth(1600);
                        fenetrePrincipale.setHeight(1000);
                        fenetrePrincipale.centerOnScreen();
                        fenetrePrincipale.setMaximized(true);
                    }
                });
            });
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Erreur lors de l'ouverture de l'application");
            alert.setContentText("Détail: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private VBox creerMenuLateral() {
        VBox menu = new VBox();
        menu.setPadding(new Insets(20, 15, 20, 15)); // Padding réduit pour plus d'espace
        // Style moderne pour le menu - compatible JavaFX avec couleur plus claire pour le logo
        menu.setStyle("-fx-background-color: #4a5568; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 5, 0);");
        menu.setPrefWidth(240);  // Taille normale du sidebar
        menu.setMinWidth(240);
        menu.setMaxWidth(240);
        // SUPPRIMER la hauteur minimale fixe pour permettre le scroll
        // menu.setMinHeight(800); // Cette ligne causait le problème de scroll

        // Logo moderne en haut avec image - VERSION COMPACTE ET CENTRÉE
        VBox logoContainer = new VBox();
        logoContainer.setAlignment(Pos.CENTER);
        logoContainer.setPadding(new Insets(5, 0, 10, 0)); // Padding réduit encore plus
        logoContainer.setMaxWidth(Double.MAX_VALUE); // Prendre toute la largeur pour centrer
        
        // Essayer de charger l'image du logo
        try {
            var logoImageUrl = getClass().getResource("/images/facturix.png");
            if (logoImageUrl != null) {
                javafx.scene.image.Image logoImage = new javafx.scene.image.Image(logoImageUrl.toExternalForm());
                ImageView logoImageView = new ImageView(logoImage);
                logoImageView.setFitWidth(450); 
                logoImageView.setFitHeight(130); 
                logoImageView.setPreserveRatio(true);
                logoImageView.setSmooth(true);
                logoContainer.getChildren().add(logoImageView);
            } else {
                // Fallback au texte si l'image n'est pas trouvée
                Label logo = new Label("FACTURIX");
                logo.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: 900; " +
                             "-fx-effect: dropshadow(gaussian, rgba(102,126,234,0.5), 8, 0, 0, 2); " +
                             "-fx-letter-spacing: 2px; -fx-font-family: 'Inter', 'Segoe UI', Arial;");
                logoContainer.getChildren().add(logo);
            }
        } catch (Exception e) {
            // Fallback au texte en cas d'erreur
            Label logo = new Label("FACTURIX");
            logo.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: 900; " +
                         "-fx-effect: dropshadow(gaussian, rgba(102,126,234,0.5), 8, 0, 0, 2); " +
                         "-fx-letter-spacing: 2px; -fx-font-family: 'Inter', 'Segoe UI', Arial;");
            logoContainer.getChildren().add(logo);
        }
        
        menu.getChildren().add(logoContainer);
       
        // Espacement très réduit entre logo et titre
        VBox espacement0 = new VBox();
        espacement0.setPrefHeight(5); // Très petit espace
        menu.getChildren().add(espacement0);
        
        // Section GESTION PRINCIPALE avec style moderne forcé
        Label sectionPrincipale = new Label("GESTION PRINCIPALE");
        sectionPrincipale.setStyle("-fx-text-fill: rgba(102,126,234,0.9); -fx-font-size: 11px; " +
                                  "-fx-font-weight: 800; -fx-padding: 6 15 12 15; -fx-letter-spacing: 1px; " +
                                  "-fx-font-family: 'Inter', 'Segoe UI', Arial;");
        menu.getChildren().add(sectionPrincipale);

        // Boutons principaux avec nouveau style forcé
        Button btnClients = creerBoutonMenu("Clients", FontAwesomeIcon.USERS);
        btnClients.setOnAction(e -> chargerVue("/fxml/clients.fxml"));

        Button btnAbonnements = creerBoutonMenu("Abonnements", FontAwesomeIcon.MOBILE_PHONE);
        btnAbonnements.setOnAction(e -> chargerVue("/fxml/contrats.fxml"));

        Button btnFactures = creerBoutonMenu("Factures Eau & Élec", FontAwesomeIcon.TINT);
        btnFactures.setOnAction(e -> chargerVue("/fxml/factures.fxml"));

        Button btnRecharges = creerBoutonMenu("Recharges", FontAwesomeIcon.CREDIT_CARD);
        btnRecharges.setOnAction(e -> chargerVue("/fxml/recharges.fxml"));

        menu.getChildren().addAll(btnClients, btnAbonnements, btnFactures, btnRecharges);
        
        // Espacement réduit
        VBox espacement1 = new VBox();
        espacement1.setPrefHeight(25); // Réduit de 35 à 25
        menu.getChildren().add(espacement1);
        
        // Section ANALYSE moderne
        Label sectionAnalyse = new Label("ANALYSE & RAPPORTS");
        sectionAnalyse.setStyle("-fx-text-fill: rgba(102,126,234,0.9); -fx-font-size: 11px; " +
                               "-fx-font-weight: 800; -fx-padding: 6 15 12 15; -fx-letter-spacing: 1px; " +
                               "-fx-font-family: 'Inter', 'Segoe UI', Arial;");
        menu.getChildren().add(sectionAnalyse);

        Button btnRapports = creerBoutonMenu("Rapports", FontAwesomeIcon.BAR_CHART);
        btnRapports.setOnAction(e -> chargerVue("/fxml/rapports.fxml"));
        menu.getChildren().add(btnRapports);

        // Espacement réduit
        VBox espacement2 = new VBox();
        espacement2.setPrefHeight(20); // Réduit de 30 à 20
        menu.getChildren().add(espacement2);

        // Section CONFIGURATION moderne
        Label sectionConfig = new Label("CONFIGURATION");
        sectionConfig.setStyle("-fx-text-fill: rgba(102,126,234,0.9); -fx-font-size: 11px; " +
                              "-fx-font-weight: 800; -fx-padding: 6 15 12 15; -fx-letter-spacing: 1px; " +
                              "-fx-font-family: 'Inter', 'Segoe UI', Arial;");
        menu.getChildren().add(sectionConfig);

        Button btnParametres = creerBoutonMenu("Paramètres", FontAwesomeIcon.COG);
        btnParametres.setOnAction(e -> chargerVue("/fxml/parametres.fxml"));
        menu.getChildren().add(btnParametres);

        // Espacement réduit
        VBox espacement3 = new VBox();
        espacement3.setPrefHeight(25); // Réduit de 35 à 25
        menu.getChildren().add(espacement3);
        
        // Section DÉCONNEXION moderne
        Label sectionDeconnexion = new Label("DÉCONNEXION");
        sectionDeconnexion.setStyle("-fx-text-fill: rgba(252,129,129,0.9); -fx-font-size: 11px; " +
                                   "-fx-font-weight: 800; -fx-padding: 6 15 12 15; -fx-letter-spacing: 1px; " +
                                   "-fx-font-family: 'Inter', 'Segoe UI', Arial;");
        menu.getChildren().add(sectionDeconnexion);

        Button btnDeconnexion = creerBoutonMenu("Se déconnecter", FontAwesomeIcon.SIGN_OUT);
        btnDeconnexion.setStyle(btnDeconnexion.getStyle() + 
                               "-fx-background-color: rgba(252,129,129,0.2); " +
                               "-fx-border-color: rgba(252,129,129,0.3); -fx-border-width: 1; -fx-border-radius: 10; " +
                               "-fx-font-family: 'Inter', 'Segoe UI', Arial;");
        btnDeconnexion.setOnAction(e -> {
            // SAUVEGARDER l'état de maximisation avant déconnexion
            boolean etaitMaximise = fenetrePrincipale.isMaximized();
            double largeurActuelle = fenetrePrincipale.getWidth();
            double hauteurActuelle = fenetrePrincipale.getHeight();
            
            // RECHARGER les identifiants depuis les paramètres (au cas où ils auraient été modifiés)
            chargerIdentifiants();
            
            // Recréer complètement l'écran de login pour éviter les problèmes de positionnement
            creerEcranLogin();
            fenetrePrincipale.setScene(sceneLogin);
            fenetrePrincipale.setTitle("Facturix - Connexion");
            
            // RESTAURER la grande taille après déconnexion avec amélioration
            javafx.application.Platform.runLater(() -> {
                try {
                    javafx.stage.Screen screen = javafx.stage.Screen.getPrimary();
                    javafx.geometry.Rectangle2D bounds = screen.getVisualBounds();
                    
                    double largeur = bounds.getWidth() * 0.95;
                    double hauteur = bounds.getHeight() * 0.90;
                    
                    fenetrePrincipale.setWidth(largeur);
                    fenetrePrincipale.setHeight(hauteur);
                    fenetrePrincipale.centerOnScreen();
                    fenetrePrincipale.setMaximized(true);
                } catch (Exception ex) {
                    fenetrePrincipale.setWidth(Math.max(largeurActuelle, 1600));
                    fenetrePrincipale.setHeight(Math.max(hauteurActuelle, 1000));
                    fenetrePrincipale.centerOnScreen();
                }
            });
        });
        menu.getChildren().add(btnDeconnexion);

        // Espacement final réduit
        VBox espacement4 = new VBox();
        espacement4.setPrefHeight(15); // Réduit de 25 à 15
        menu.getChildren().add(espacement4);



        return menu;
    }

    private Button creerBoutonMenu(String texte, FontAwesomeIcon icon) {
        Button btn = new Button(texte);

        FontAwesomeIconView iconView = new FontAwesomeIconView(icon);
        iconView.setSize("16");
        iconView.setFill(javafx.scene.paint.Color.web("rgba(226,232,240,0.9)"));
        btn.setGraphic(iconView);

        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        
        // Style inline forcé pour s'assurer que les styles s'appliquent
        btn.setStyle(
                "-fx-background-color: transparent; " +
                "-fx-text-fill: rgba(226,232,240,0.9); " +
                "-fx-font-size: 14px; " +
                "-fx-font-weight: 600; " +
                "-fx-padding: 12 18; " +
                "-fx-cursor: hand; " +
                "-fx-background-radius: 10; " +
                "-fx-graphic-text-gap: 15; " +
                "-fx-border-radius: 10; " +
                "-fx-font-family: 'Inter', 'Segoe UI', Arial; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 3, 0, 0, 1);"
        );

        // Effets hover modernes avec styles inline compatibles JavaFX
        btn.setOnMouseEntered(e -> {
            btn.setStyle(
                    "-fx-background-color: rgba(102,126,234,0.15); " +
                    "-fx-text-fill: white; " +
                    "-fx-font-size: 14px; " +
                    "-fx-font-weight: 600; " +
                    "-fx-padding: 12 18; " +
                    "-fx-cursor: hand; " +
                    "-fx-background-radius: 10; " +
                    "-fx-graphic-text-gap: 15; " +
                    "-fx-border-radius: 10; " +
                    "-fx-border-color: rgba(102,126,234,0.3); " +
                    "-fx-border-width: 1; " +
                    "-fx-font-family: 'Inter', 'Segoe UI', Arial; " +
                    "-fx-effect: dropshadow(gaussian, rgba(102,126,234,0.2), 8, 0, 0, 2); " +
                    "-fx-scale-x: 1.02; -fx-scale-y: 1.02;"
            );
            iconView.setFill(javafx.scene.paint.Color.web("rgba(102,126,234,0.9)"));
        });
        
        btn.setOnMouseExited(e -> {
            btn.setStyle(
                    "-fx-background-color: transparent; " +
                    "-fx-text-fill: rgba(226,232,240,0.9); " +
                    "-fx-font-size: 14px; " +
                    "-fx-font-weight: 600; " +
                    "-fx-padding: 12 18; " +
                    "-fx-cursor: hand; " +
                    "-fx-background-radius: 10; " +
                    "-fx-graphic-text-gap: 15; " +
                    "-fx-border-radius: 10; " +
                    "-fx-font-family: 'Inter', 'Segoe UI', Arial; " +
                    "-fx-scale-x: 1.0; -fx-scale-y: 1.0; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 3, 0, 0, 1);"
            );
            iconView.setFill(javafx.scene.paint.Color.web("rgba(226,232,240,0.9)"));
        });

        return btn;
    }

    private void chargerVue(String fxmlPath) {
        try {
            // Vérifier si la ressource existe
            var resourceUrl = getClass().getResource(fxmlPath);
            if (resourceUrl == null) {
                throw new IOException("Fichier FXML non trouvé: " + fxmlPath);
            }
            
            FXMLLoader loader = new FXMLLoader(resourceUrl);
            javafx.scene.Parent vue = loader.load();
            layoutPrincipal.setCenter(vue);
        } catch (Exception e) {
            System.err.println("Erreur de chargement de la vue: " + fxmlPath);
            e.printStackTrace();

            // Créer une page d'erreur simple
            VBox errorBox = new VBox(20);
            errorBox.setAlignment(Pos.CENTER);
            errorBox.setPadding(new Insets(50));
            
            Label titleLabel = new Label("Erreur de chargement");
            titleLabel.setStyle("-fx-text-fill: #e53e3e; -fx-font-size: 24px; -fx-font-weight: bold;");
            
            Label messageLabel = new Label("Impossible de charger: " + fxmlPath);
            messageLabel.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 16px;");
            
            Label detailLabel = new Label("Détail: " + e.getMessage());
            detailLabel.setStyle("-fx-text-fill: #718096; -fx-font-size: 14px;");
            detailLabel.setWrapText(true);
            
            Button retryButton = new Button("Retour aux Clients");
            retryButton.setStyle("-fx-background-color: #4299e1; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5;");
            retryButton.setOnAction(e2 -> {
                // Essayer de charger la page clients par défaut
                try {
                    var clientsUrl = getClass().getResource("/fxml/clients.fxml");
                    if (clientsUrl != null) {
                        FXMLLoader loader = new FXMLLoader(clientsUrl);
                        javafx.scene.Parent vue = loader.load();
                        layoutPrincipal.setCenter(vue);
                    } else {
                        // Si même clients.fxml n'existe pas, créer une page simple
                        creerPageParDefaut();
                    }
                } catch (Exception ex) {
                    creerPageParDefaut();
                }
            });
            
            errorBox.getChildren().addAll(titleLabel, messageLabel, detailLabel, retryButton);
            layoutPrincipal.setCenter(errorBox);
        }
    }
    
   
    public static void main(String[] args) {
        launch();
    }
    
    private void creerPageParDefaut() {
        VBox defaultBox = new VBox();
        defaultBox.setAlignment(javafx.geometry.Pos.CENTER);
        defaultBox.setSpacing(20);
        defaultBox.setPadding(new javafx.geometry.Insets(50));
        
        Label welcomeLabel = new Label("Bienvenue dans Facturix");
        welcomeLabel.setStyle("-fx-text-fill: #2d3748; -fx-font-size: 28px; -fx-font-weight: bold;");
        
        Label infoLabel = new Label("Système de Gestion Client & Services");
        infoLabel.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 18px;");
        
        Label statusLabel = new Label("Les fichiers FXML sont en cours de configuration...");
        statusLabel.setStyle("-fx-text-fill: #718096; -fx-font-size: 14px;");
        
        defaultBox.getChildren().addAll(welcomeLabel, infoLabel, statusLabel);
        layoutPrincipal.setCenter(defaultBox);
    }
}