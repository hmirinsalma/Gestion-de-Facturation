package com.facturix.facturixapp.controller;

import com.facturix.facturixapp.service.ClientService;
import com.facturix.facturixapp.model.Client;
import com.facturix.facturixapp.model.Client.StatutClient;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;

import java.util.*;
import java.util.stream.Collectors;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;


public class ClientController implements Initializable {

    // Éléments de l'interface utilisateur
    @FXML private TextField rechercheField;
    @FXML private ComboBox<String> filtreStatutCombo;
    @FXML private Button btnAjouter;
    @FXML private Button btnModifier;
    @FXML private Button btnVoirDetails;
    @FXML private Button btnSupprimer;
    @FXML private TableView<Client> tableClients;
  
    // Colonnes du tableau
    @FXML private TableColumn<Client, String> colNom;
    @FXML private TableColumn<Client, String> colPrenom;
    @FXML private TableColumn<Client, String> colTelephone;
    @FXML private TableColumn<Client, String> colEmail;
    @FXML private TableColumn<Client, String> colAdresse;
    @FXML private TableColumn<Client, String> colStatut;

    // Service pour gérer les données des clients
    private ClientService clientService;
    private ObservableList<Client> listeClients;
    private FilteredList<Client> clientsFiltres;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        clientService = new ClientService();
        listeClients = FXCollections.observableArrayList();

        configurerTableau();
        configurerFiltres();
        chargerClients();
        configurerBoutons();
        mettreAJourStatistiques();
        
        // FORCER LE STYLE DES CELLULES APRÈS INITIALISATION
        forcerStyleTableau();
    }
    
    private void forcerStyleTableau() {
        // SOLUTION ULTRA-AGRESSIVE POUR FORCER LA VISIBILITÉ DU TEXTE
        javafx.application.Platform.runLater(() -> {
            // 1. Forcer le style sur les lignes
            tableClients.setRowFactory(tv -> {
                TableRow<Client> row = new TableRow<Client>() {
                    @Override
                    protected void updateItem(Client item, boolean empty) {
                        super.updateItem(item, empty);
                        if (!empty && item != null) {
                            // Style inline direct sur la ligne
                            setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px; -fx-background-color: white;");
                        }
                    }
                };
                return row;
            });
            
            // 2. Forcer le rafraîchissement multiple
            tableClients.refresh();
            
            // 3. Appliquer le style après un délai supplémentaire
            javafx.application.Platform.runLater(() -> {
                tableClients.refresh();
                // Forcer le style sur chaque cellule visible
                for (int i = 0; i < tableClients.getItems().size(); i++) {
                    TableRow<Client> row = (TableRow<Client>) tableClients.queryAccessibleAttribute(
                        javafx.scene.AccessibleAttribute.ROW_AT_INDEX, i);
                    if (row != null) {
                        row.setStyle("-fx-text-fill: black !important; -fx-font-weight: bold; -fx-font-size: 16px;");
                    }
                }
            });
        });
    }


    private void configurerTableau() {
        // Liaison des colonnes avec les propriétés des clients
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        
        // FORCER LA COULEUR DU TEXTE - VERSION ULTRA-AGRESSIVE
        colNom.setCellFactory(column -> {
            return new TableCell<Client, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        // Créer un Label avec style forcé
                        Label label = new Label(item);
                        label.setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                        label.setTextFill(javafx.scene.paint.Color.BLACK);
                        
                        // Utiliser le Label comme graphique au lieu du texte
                        setGraphic(label);
                        setText(null);
                        
                        // Style de secours sur la cellule
                        setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                        setTextFill(javafx.scene.paint.Color.BLACK);
                    }
                }
            };
        });
        
        colPrenom.setCellFactory(column -> {
            return new TableCell<Client, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        Label label = new Label(item);
                        label.setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                        label.setTextFill(javafx.scene.paint.Color.BLACK);
                        setGraphic(label);
                        setText(null);
                        setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                        setTextFill(javafx.scene.paint.Color.BLACK);
                    }
                }
            };
        });
        
        colTelephone.setCellFactory(column -> {
            return new TableCell<Client, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        Label label = new Label(item);
                        label.setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                        label.setTextFill(javafx.scene.paint.Color.BLACK);
                        setGraphic(label);
                        setText(null);
                        setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                        setTextFill(javafx.scene.paint.Color.BLACK);
                    }
                }
            };
        });
        
        colEmail.setCellFactory(column -> {
            return new TableCell<Client, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        Label label = new Label(item);
                        label.setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                        label.setTextFill(javafx.scene.paint.Color.BLACK);
                        setGraphic(label);
                        setText(null);
                        setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                        setTextFill(javafx.scene.paint.Color.BLACK);
                    }
                }
            };
        });
        
        colAdresse.setCellFactory(column -> {
            return new TableCell<Client, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        Label label = new Label(item);
                        label.setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                        label.setTextFill(javafx.scene.paint.Color.BLACK);
                        setGraphic(label);
                        setText(null);
                        setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                        setTextFill(javafx.scene.paint.Color.BLACK);
                    }
                }
            };
        });
        
        // Colonne statut avec un badge coloré
        colStatut.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getStatut().getLibelle()));
        
        colStatut.setCellFactory(column -> new TableCell<Client, String>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(statut);
                    badge.setStyle("-fx-background-radius: 8; -fx-padding: 4 10; -fx-font-size: 12px; -fx-font-weight: bold;");
                    
                    // Couleur selon le statut
                    if ("Actif".equals(statut)) {
                        badge.setStyle(badge.getStyle() + "-fx-background-color: #10b981; -fx-text-fill: white;");
                    } else {
                        badge.setStyle(badge.getStyle() + "-fx-background-color: #ef4444; -fx-text-fill: white;");
                    }
                    
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        tableClients.setItems(listeClients);
    }


    private void configurerFiltres() {
        // Options du filtre par statut
        filtreStatutCombo.getItems().addAll("Tous", "Actif", "Inactif", "Suspendu");
        filtreStatutCombo.setValue("Tous");

        // Création de la liste filtrée
        clientsFiltres = new FilteredList<>(listeClients, p -> true);
        tableClients.setItems(clientsFiltres);

        // Écoute des changements dans la barre de recherche
        rechercheField.textProperty().addListener((observable, oldValue, newValue) -> {
            appliquerFiltres();
        });

        // Écoute des changements dans le filtre de statut
        filtreStatutCombo.setOnAction(e -> appliquerFiltres());
    }


    private void appliquerFiltres() {
        clientsFiltres.setPredicate(client -> {
            // Filtre par texte de recherche avec gestion des valeurs nulles
            String recherche = rechercheField.getText();
            if (recherche != null && !recherche.isEmpty()) {
                String rechercheMin = recherche.toLowerCase();
                
                String nom = (client.getNom() != null) ? client.getNom().toLowerCase() : "";
                String prenom = (client.getPrenom() != null) ? client.getPrenom().toLowerCase() : "";
                String email = (client.getEmail() != null) ? client.getEmail().toLowerCase() : "";
                
                if (!nom.contains(rechercheMin) &&
                    !prenom.contains(rechercheMin) &&
                    !email.contains(rechercheMin)) {
                    return false;
                }
            }

            // Filtre par statut
            String statut = filtreStatutCombo.getValue();
            if (!"Tous".equals(statut)) {
                if (client.getStatut() == null || !client.getStatut().getLibelle().equals(statut)) {
                    return false;
                }
            }

            return true;
        });
    }


    private void configurerBoutons() {
        // Désactiver les boutons au démarrage  
        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
        
        // Activer/désactiver selon la sélection dans le tableau
        tableClients.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            btnModifier.setDisable(!hasSelection);
            btnVoirDetails.setDisable(!hasSelection);
            btnSupprimer.setDisable(!hasSelection);
        });
    }


    private void chargerClients() {
        List<Client> clients = clientService.getTousLesClients();
        
        // Supprimer TOUS les doublons avec gestion des valeurs nulles
        List<Client> clientsSansDoublons = new ArrayList<>();
        Set<String> clientsVus = new HashSet<>();
        
        for (Client client : clients) {
            // Créer une clé unique avec gestion des valeurs nulles
            String nom = (client.getNom() != null) ? client.getNom().toLowerCase().trim() : "null";
            String prenom = (client.getPrenom() != null) ? client.getPrenom().toLowerCase().trim() : "null";
            String telephone = (client.getTelephone() != null) ? client.getTelephone().trim() : "null";
            String email = (client.getEmail() != null) ? client.getEmail().toLowerCase().trim() : "null";
            
            String cleUnique = nom + "_" + prenom + "_" + telephone + "_" + email;
            
            if (!clientsVus.contains(cleUnique)) {
                clientsVus.add(cleUnique);
                clientsSansDoublons.add(client);
            }
        }
        
        listeClients.setAll(clientsSansDoublons);
        
        // FORCER LE RAFRAÎCHISSEMENT SIMPLE
        javafx.application.Platform.runLater(() -> {
            tableClients.refresh();
        });
    }

    

 
    public void ajouterClient() {
        Dialog<Client> dialog = creerFormulaireClient(null);
        Optional<Client> resultat = dialog.showAndWait();

        resultat.ifPresent(client -> {
            if (clientService.ajouterClient(client)) {
                chargerClients();
                mettreAJourStatistiques();
                afficherSucces("Client ajouté avec succès !");
            } else {
                afficherErreur("Erreur", "Impossible d'ajouter le client");
            }
        });
    }


    public void modifierClient() {
        Client selected = tableClients.getSelectionModel().getSelectedItem();
        if (selected != null) {
            modifierClient(selected);
        } else {
            afficherErreur("Erreur", "Veuillez sélectionner un client");
        }
    }

 
    public void supprimerClient() {
        Client selected = tableClients.getSelectionModel().getSelectedItem();
        if (selected != null) {
            supprimerClient(selected);
        } else {
            afficherErreur("Erreur", "Veuillez sélectionner un client");
        }
    }


    private void modifierClient(Client client) {
        Dialog<Client> dialog = creerFormulaireClient(client);
        Optional<Client> resultat = dialog.showAndWait();

        resultat.ifPresent(clientModifie -> {
            if (clientService.modifierClient(clientModifie)) {
                chargerClients();
                mettreAJourStatistiques();
                afficherSucces("Client modifié avec succès !");
            } else {
                afficherErreur("Erreur", "Impossible de modifier le client");
            }
        });
    }


    private void supprimerClient(Client client) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer le client");
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer " + client.getNomComplet() + " ?");

        Optional<ButtonType> resultat = confirmation.showAndWait();
        if (resultat.isPresent() && resultat.get() == ButtonType.OK) {
            if (clientService.supprimerClient(client.getId())) {
                chargerClients();
                mettreAJourStatistiques();
                afficherSucces("Client supprimé avec succès !");
            } else {
                afficherErreur("Erreur", "Impossible de supprimer le client");
            }
        }
    }

  
    private Dialog<Client> creerFormulaireClient(Client client) {
        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle(client == null ? "Nouveau Client" : "Modifier Client");

        ButtonType btnOk = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);
        grille.setPadding(new Insets(20));

        // Création des champs du formulaire
        TextField nomField = new TextField();
        TextField prenomField = new TextField();
        TextField telField = new TextField();
        TextField emailField = new TextField();
        TextField adresseField = new TextField();
        ComboBox<StatutClient> statutCombo = new ComboBox<>();
        statutCombo.getItems().addAll(StatutClient.values());

        // Remplissage des champs si on modifie un client existant
        if (client != null) {
            nomField.setText(client.getNom());
            prenomField.setText(client.getPrenom());
            telField.setText(client.getTelephone());
            emailField.setText(client.getEmail());
            adresseField.setText(client.getAdresse());
            statutCombo.setValue(client.getStatut());
        } else {
            statutCombo.setValue(StatutClient.ACTIF);
        }

        // Ajout des champs à la grille
        grille.add(new Label("Nom:"), 0, 0);
        grille.add(nomField, 1, 0);
        grille.add(new Label("Prénom:"), 0, 1);
        grille.add(prenomField, 1, 1);
        grille.add(new Label("Téléphone:"), 0, 2);
        grille.add(telField, 1, 2);
        grille.add(new Label("Email:"), 0, 3);
        grille.add(emailField, 1, 3);
        grille.add(new Label("Adresse:"), 0, 4);
        grille.add(adresseField, 1, 4);
        grille.add(new Label("Statut:"), 0, 5);
        grille.add(statutCombo, 1, 5);

        dialog.getDialogPane().setContent(grille);

        // Traitement du résultat du formulaire
        dialog.setResultConverter(bouton -> {
            if (bouton == btnOk) {
                // Vérification des champs obligatoires
                if (nomField.getText().trim().isEmpty() || prenomField.getText().trim().isEmpty()) {
                    afficherErreur("Erreur", "Le nom et prénom sont obligatoires");
                    return null;
                }

                Client nouveauClient = client != null ? client : new Client();
                nouveauClient.setNom(nomField.getText().trim());
                nouveauClient.setPrenom(prenomField.getText().trim());
                nouveauClient.setTelephone(telField.getText().trim());
                nouveauClient.setEmail(emailField.getText().trim());
                nouveauClient.setAdresse(adresseField.getText().trim());
                nouveauClient.setStatut(statutCombo.getValue());

                return nouveauClient;
            }
            return null;
        });

        return dialog;
    }

 
    private void afficherSucces(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void voirDetails() {
        Client selected = tableClients.getSelectionModel().getSelectedItem();
        if (selected != null) {
            afficherDetailsClient(selected);
        } else {
            afficherErreur("Erreur", "Veuillez sélectionner un client");
        }
    }

   
    private void afficherDetailsClient(Client client) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails du Client");
        alert.setHeaderText("Client: " + client.getNomComplet());
        
        String details = String.format(
            "Nom: %s\nPrénom: %s\nTéléphone: %s\nEmail: %s\nAdresse: %s\nStatut: %s",
            client.getNom(),
            client.getPrenom(),
            client.getTelephone() != null ? client.getTelephone() : "Non renseigné",
            client.getEmail() != null ? client.getEmail() : "Non renseigné",
            client.getAdresse() != null ? client.getAdresse() : "Non renseignée",
            client.getStatut().getLibelle()
        );
        
        alert.setContentText(details);
        alert.showAndWait();
    }

  
    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void mettreAJourStatistiques() {
        // Statistiques supprimées - plus besoin de cette méthode
        // Cette méthode est conservée pour éviter les erreurs de compilation
    }
}