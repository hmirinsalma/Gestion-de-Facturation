package com.facturix.facturixapp.controller;

import com.facturix.facturixapp.service.ClientService;
import com.facturix.facturixapp.service.RechargeService;
import com.facturix.facturixapp.dao.RechargeDAO;
import com.facturix.facturixapp.dao.TypeRechargeDAO;
import com.facturix.facturixapp.model.Client;
import com.facturix.facturixapp.model.Recharge;
import com.facturix.facturixapp.model.TypeRecharge;
import com.facturix.facturixapp.util.TicketGenerator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.*;
import java.util.stream.Collectors;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour gérer les recharges de cartes et téléphones
 * Permet de faire des recharges tramway/bus et téléphone
 */
public class RechargeController {

    // Labels pour les statistiques - SUPPRIMÉS
    // @FXML private Label totalRechargesLabel;
    // @FXML private Label rechargesTramwayBusLabel;
    // @FXML private Label rechargesTelephoneLabel;
    
    // Tableaux pour afficher les recharges - REMPLACÉ PAR UN SEUL TABLEAU
    @FXML private TableView<Recharge> tableRecharges;
    
    // Boutons d'action
    @FXML private Button btnAjouter;
    @FXML private Button btnVoirTicket;
    
    // Boutons de navigation
    @FXML private Button btnTramwayBus;
    @FXML private Button btnTelephone;
    @FXML private Button btnHistorique;
    
    // Filtres
    @FXML private TextField rechercheField;
    
    // Colonnes du tableau unique
    @FXML private TableColumn<Recharge, String> colClient;
    @FXML private TableColumn<Recharge, String> colCategorie;
    @FXML private TableColumn<Recharge, String> colType;
    @FXML private TableColumn<Recharge, String> colNumero;
    @FXML private TableColumn<Recharge, Double> colMontant;
    @FXML private TableColumn<Recharge, LocalDate> colDate;
    @FXML private TableColumn<Recharge, String> colStatut;

    // Services pour accéder aux données
    private RechargeService serviceRecharge;
    private ClientService serviceClient;
    
    // Listes pour remplir le tableau
    private ObservableList<Recharge> listeTramwayBus = FXCollections.observableArrayList();
    private ObservableList<Recharge> listeTelephone = FXCollections.observableArrayList();
    private ObservableList<Recharge> listeHistorique = FXCollections.observableArrayList();
    
    // Mode d'affichage actuel
    private String modeAffichage = "TRAMWAY"; // TRAMWAY, TELEPHONE, HISTORIQUE

    @FXML
    public void initialize() {
        // Créer les services
        serviceRecharge = new RechargeService();
        serviceClient = new ClientService();

        // Préparer le tableau
        preparerTableau();
        
        // Charger les données
        chargerRecharges();
        mettreAJourStats();

        // Préparer les boutons
        if (btnAjouter != null) {
            btnAjouter.setOnAction(e -> ajouterRecharge());
        }
        if (btnVoirTicket != null) {
            btnVoirTicket.setOnAction(e -> voirTicket());
        }
        
        // Désactiver le bouton ticket au début
        if (btnVoirTicket != null) btnVoirTicket.setDisable(true);
        
        // Écouter les sélections pour activer/désactiver le bouton ticket
        tableRecharges.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean quelqueChoseSelectionne = newSelection != null;
            if (btnVoirTicket != null) btnVoirTicket.setDisable(!quelqueChoseSelectionne);
        });
        
        // Configurer les boutons de navigation
        configurerBoutonsNavigation();
        
        // Afficher Tramway/Bus par défaut
        afficherTramwayBus();
        
        // FORCER LE STYLE DES CELLULES APRÈS INITIALISATION
        forcerStyleTableau();
    }
    
    private void configurerBoutonsNavigation() {
        // Style des boutons selon l'état actif/inactif
        if (btnTramwayBus != null) {
            btnTramwayBus.setOnAction(e -> afficherTramwayBus());
        }
        if (btnTelephone != null) {
            btnTelephone.setOnAction(e -> afficherTelephone());
        }
        if (btnHistorique != null) {
            btnHistorique.setOnAction(e -> afficherHistorique());
        }
    }
    
    @FXML
    public void afficherTramwayBus() {
        modeAffichage = "TRAMWAY";
        tableRecharges.setItems(listeTramwayBus);
        
        // Mettre à jour les styles des boutons
        if (btnTramwayBus != null) btnTramwayBus.setStyle("-fx-background-color: #667eea;");
        if (btnTelephone != null) btnTelephone.setStyle("-fx-background-color: #48bb78;");
        if (btnHistorique != null) btnHistorique.setStyle("-fx-background-color: #4299e1;");
    }
    
    @FXML
    public void afficherTelephone() {
        modeAffichage = "TELEPHONE";
        tableRecharges.setItems(listeTelephone);
        
        // Mettre à jour les styles des boutons
        if (btnTramwayBus != null) btnTramwayBus.setStyle("-fx-background-color: #38b2ac;");
        if (btnTelephone != null) btnTelephone.setStyle("-fx-background-color: #667eea;");
        if (btnHistorique != null) btnHistorique.setStyle("-fx-background-color: #4299e1;");
    }
    
    @FXML
    public void afficherHistorique() {
        modeAffichage = "HISTORIQUE";
        tableRecharges.setItems(listeHistorique);
        
        // Mettre à jour les styles des boutons
        if (btnTramwayBus != null) btnTramwayBus.setStyle("-fx-background-color: #38b2ac;");
        if (btnTelephone != null) btnTelephone.setStyle("-fx-background-color: #48bb78;");
        if (btnHistorique != null) btnHistorique.setStyle("-fx-background-color: #667eea;");
    }
    
    private void forcerStyleTableau() {
        // SOLUTION ULTRA-AGRESSIVE POUR FORCER LA VISIBILITÉ DU TEXTE
        javafx.application.Platform.runLater(() -> {
            // 1. Forcer le style sur les lignes
            tableRecharges.setRowFactory(tv -> {
                TableRow<Recharge> row = new TableRow<Recharge>() {
                    @Override
                    protected void updateItem(Recharge item, boolean empty) {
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
            tableRecharges.refresh();
            
            // 3. Appliquer le style après un délai supplémentaire
            javafx.application.Platform.runLater(() -> {
                tableRecharges.refresh();
            });
        });
    }
    // Préparer le tableau unique
    private void preparerTableau() {
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientNom"));
        
        // FORCER LA COULEUR DU TEXTE POUR TOUTES LES COLONNES - VERSION ULTRA-AGRESSIVE
        colClient.setCellFactory(column -> new TableCell<Recharge, String>() {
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
        });
        
        colCategorie.setCellValueFactory(cellData -> {
            TypeRecharge type = cellData.getValue().getTypeRecharge();
            return new javafx.beans.property.SimpleStringProperty(type != null ? type.getCategorie() : "");
        });
        
        colCategorie.setCellFactory(column -> new TableCell<Recharge, String>() {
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
        });
        
        colType.setCellValueFactory(cellData -> {
            TypeRecharge type = cellData.getValue().getTypeRecharge();
            if (type != null) {
                if ("Tramway".equals(type.getCategorie()) || "Bus".equals(type.getCategorie())) {
                    return new javafx.beans.property.SimpleStringProperty(type.getTypeCarte());
                } else {
                    return new javafx.beans.property.SimpleStringProperty(type.getOperateur());
                }
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });
        
        colType.setCellFactory(column -> new TableCell<Recharge, String>() {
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
        });
        
        colNumero.setCellValueFactory(cellData -> {
            Recharge recharge = cellData.getValue();
            if (recharge.getNumeroCarte() != null && !recharge.getNumeroCarte().isEmpty()) {
                return new javafx.beans.property.SimpleStringProperty(recharge.getNumeroCarte());
            } else if (recharge.getNumeroTelephone() != null && !recharge.getNumeroTelephone().isEmpty()) {
                return new javafx.beans.property.SimpleStringProperty(recharge.getNumeroTelephone());
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });
        
        colNumero.setCellFactory(column -> new TableCell<Recharge, String>() {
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
        });
        
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateRecharge"));
        colStatut.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatut().getLibelle())
        );
        
        colStatut.setCellFactory(column -> new TableCell<Recharge, String>() {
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
        });
        
        // Formater l'affichage du montant
        colMontant.setCellFactory(col -> new TableCell<Recharge, Double>() {
            @Override
            protected void updateItem(Double montant, boolean empty) {
                super.updateItem(montant, empty);
                if (empty || montant == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label label = new Label(String.format("%.2f DH", montant));
                    label.setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                    label.setTextFill(javafx.scene.paint.Color.BLACK);
                    setGraphic(label);
                    setText(null);
                    setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                    setTextFill(javafx.scene.paint.Color.BLACK);
                }
            }
        });
        
        // Formater l'affichage de la date
        colDate.setCellFactory(col -> new TableCell<Recharge, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label label = new Label(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                    label.setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                    label.setTextFill(javafx.scene.paint.Color.BLACK);
                    setGraphic(label);
                    setText(null);
                    setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 16px;");
                    setTextFill(javafx.scene.paint.Color.BLACK);
                }
            }
        });
    }

    // Ajouter une nouvelle recharge (méthode principale)
    public void ajouterRecharge() {
        // Afficher un dialog pour choisir le type de recharge
        javafx.scene.control.ChoiceDialog<String> dialog = new javafx.scene.control.ChoiceDialog<>("Tramway/Bus", "Tramway/Bus", "Téléphone");
        dialog.setTitle("Type de Recharge");
        dialog.setHeaderText("Choisir le type de recharge");
        dialog.setContentText("Type:");

        java.util.Optional<String> result = dialog.showAndWait();
        result.ifPresent(type -> {
            if ("Tramway/Bus".equals(type)) {
                nouvelleRechargeTramway();
            } else if ("Téléphone".equals(type)) {
                nouvelleRechargeTelephone();
            }
        });
    }

    // Méthodes pour les boutons FXML
    @FXML
    public void modifierRecharge() {
        Recharge selected = getSelectedRecharge();
        if (selected != null) {
            montrerErreur("Info", "Modification de recharge à implémenter");
        } else {
            montrerErreur("Erreur", "Veuillez sélectionner une recharge");
        }
    }

    @FXML
    public void supprimerRecharge() {
        Recharge selected = getSelectedRecharge();
        if (selected != null) {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Confirmation");
            confirmation.setHeaderText("Supprimer la recharge");
            confirmation.setContentText("Êtes-vous sûr de vouloir supprimer cette recharge ?");

            Optional<ButtonType> resultat = confirmation.showAndWait();
            if (resultat.isPresent() && resultat.get() == ButtonType.OK) {
                if (serviceRecharge.supprimerRecharge(selected.getId())) {
                    chargerRecharges();
                    mettreAJourStats();
                    montrerSucces("Recharge supprimée !");
                } else {
                    montrerErreur("Erreur", "Impossible de supprimer la recharge");
                }
            }
        } else {
            montrerErreur("Erreur", "Veuillez sélectionner une recharge");
        }
    }

    @FXML
    public void voirDetails() {
        Recharge selected = getSelectedRecharge();
        if (selected != null) {
            afficherDetails(selected);
        } else {
            montrerErreur("Erreur", "Veuillez sélectionner une recharge");
        }
    }

    @FXML
    public void voirTicket() {
        Recharge selected = getSelectedRecharge();
        if (selected != null) {
            // Déterminer le type de recharge et générer le ticket approprié
            if (selected.getTypeRecharge() != null && selected.getTypeRecharge().getCategorie() != null) {
                String categorie = selected.getTypeRecharge().getCategorie();
                if ("Tramway".equals(categorie) || "Bus".equals(categorie)) {
                    genererEtAfficherTicketTramway(selected);
                } else if ("Telephone".equals(categorie)) {
                    genererEtAfficherTicketTelephone(selected);
                }
            } else {
                montrerErreur("Erreur", "Type de recharge non défini");
            }
        } else {
            montrerErreur("Erreur", "Veuillez sélectionner une recharge");
        }
    }

    // Méthode utilitaire pour obtenir la recharge sélectionnée
    private Recharge getSelectedRecharge() {
        return tableRecharges.getSelectionModel().getSelectedItem();
    }

    // Charger toutes les recharges depuis la base
    private void chargerRecharges() {
        List<Recharge> toutes = serviceRecharge.getToutesLesRecharges();
        
        // Supprimer TOUS les doublons avec gestion des valeurs nulles
        List<Recharge> rechargesSansDoublons = new ArrayList<>();
        Set<String> rechargesVues = new HashSet<>();
        
        for (Recharge recharge : toutes) {
            // Créer une clé unique avec gestion des valeurs nulles
            String clientNom = (recharge.getClientNom() != null) ? recharge.getClientNom().trim() : "null";
            String typeNom = (recharge.getTypeRecharge() != null && recharge.getTypeRecharge().getDescription() != null) 
                            ? recharge.getTypeRecharge().getDescription().trim() : "null";
            String numeroTelephone = (recharge.getNumeroTelephone() != null) ? recharge.getNumeroTelephone().trim() : "null";
            String numeroCarte = (recharge.getNumeroCarte() != null) ? recharge.getNumeroCarte().trim() : "null";
            String dateStr = (recharge.getDateRecharge() != null) ? recharge.getDateRecharge().toString() : "null";
            
            String cleUnique = clientNom + "_" + 
                              recharge.getMontant() + "_" + 
                              dateStr + "_" + 
                              typeNom + "_" +
                              numeroTelephone + "_" +
                              numeroCarte;
            
            if (!rechargesVues.contains(cleUnique)) {
                rechargesVues.add(cleUnique);
                rechargesSansDoublons.add(recharge);
            }
        }
        
        listeHistorique.setAll(rechargesSansDoublons);
        
        listeTramwayBus.clear();
        listeTelephone.clear();
        
        for (Recharge r : rechargesSansDoublons) {
            if (r.getTypeRecharge() != null && r.getTypeRecharge().getCategorie() != null) {
                String categorie = r.getTypeRecharge().getCategorie();
                if ("Tramway".equals(categorie) || "Bus".equals(categorie)) {
                    listeTramwayBus.add(r);
                } else if ("Telephone".equals(categorie)) {
                    listeTelephone.add(r);
                }
            }
        }
    }

    // Mettre à jour les statistiques affichées
    private void mettreAJourStats() {
        // Statistiques supprimées - plus besoin de cette méthode
        /*
        int total = serviceRecharge.compterRecharges();
        
        RechargeDAO dao = new RechargeDAO();
        int tramwayBus = dao.compterRechargesParCategorie("Tramway") + 
                        dao.compterRechargesParCategorie("Bus");
        int telephone = dao.compterRechargesParCategorie("Telephone");
        
        totalRechargesLabel.setText(String.valueOf(total));
        rechargesTramwayBusLabel.setText(String.valueOf(tramwayBus));
        rechargesTelephoneLabel.setText(String.valueOf(telephone));
        */
    }

    // Trouver ou créer un client
    private Client obtenirClient(String nom, String prenom, String email, String telephone) {
        List<Client> clients = serviceClient.getTousLesClients();
        
        for (Client c : clients) {
            if (c.getNom().equalsIgnoreCase(nom.trim()) && 
                c.getPrenom().equalsIgnoreCase(prenom.trim()) && 
                c.getTelephone().equals(telephone.trim())) {
                return c;
            }
        }
        
        Client nouveau = new Client();
        nouveau.setNom(nom.trim());
        nouveau.setPrenom(prenom.trim());
        nouveau.setEmail(email.trim());
        nouveau.setTelephone(telephone.trim());
        nouveau.setStatut(Client.StatutClient.ACTIF);

        if (serviceClient.ajouterClient(nouveau)) {
            return nouveau;
        }
        
        return null;
    }

    // Créer une nouvelle recharge tramway
    private void nouvelleRechargeTramway() {
        Dialog<Recharge> dialog = creerDialogTramway();
        Optional<Recharge> resultat = dialog.showAndWait();
        
        resultat.ifPresent(recharge -> {
            if (serviceRecharge.ajouterRecharge(recharge)) {
                chargerRecharges();
                mettreAJourStats();
                montrerSucces("Recharge ajoutée !");
            } else {
                montrerErreur("Erreur", "Impossible d'ajouter la recharge");
            }
        });
    }

    // Créer une nouvelle recharge téléphone
    private void nouvelleRechargeTelephone() {
        Dialog<Recharge> dialog = creerDialogTelephone();
        Optional<Recharge> resultat = dialog.showAndWait();
        
        resultat.ifPresent(recharge -> {
            if (serviceRecharge.ajouterRecharge(recharge)) {
                chargerRecharges();
                mettreAJourStats();
                montrerSucces("Recharge ajoutée !");
            } else {
                montrerErreur("Erreur", "Impossible d'ajouter la recharge");
            }
        });
    }

    // Créer la fenêtre pour recharge tramway/bus
    private Dialog<Recharge> creerDialogTramway() {
        Dialog<Recharge> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle Recharge Tramway/Bus");

        ButtonType btnOk = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        VBox contenu = new VBox(15);
        contenu.setPadding(new Insets(20));

        Label titre = new Label("🚊 Recharge Carte Tramway/Bus");
        titre.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);

        // === SECTION CLIENT ===
        Label clientSectionLabel = new Label("👤 Informations Client");
        clientSectionLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #667eea;");
        
        // Choix entre client existant ou nouveau
        RadioButton clientExistantRadio = new RadioButton("Client existant");
        RadioButton nouveauClientRadio = new RadioButton("Nouveau client");
        ToggleGroup clientToggleGroup = new ToggleGroup();
        clientExistantRadio.setToggleGroup(clientToggleGroup);
        nouveauClientRadio.setToggleGroup(clientToggleGroup);
        nouveauClientRadio.setSelected(true); // Par défaut nouveau client
        
        HBox clientChoixBox = new HBox(20);
        clientChoixBox.getChildren().addAll(clientExistantRadio, nouveauClientRadio);
        
        // ComboBox pour clients existants
        ComboBox<Client> clientExistantCombo = new ComboBox<>();
        clientExistantCombo.getItems().addAll(serviceClient.getTousLesClients());
        clientExistantCombo.setConverter(new javafx.util.StringConverter<Client>() {
            @Override
            public String toString(Client client) {
                return client != null ? client.getNomComplet() + " - " + client.getTelephone() : "";
            }
            @Override
            public Client fromString(String string) {
                return null;
            }
        });
        clientExistantCombo.setDisable(true); // Désactivé par défaut
        
        // Champs pour nouveau client
        TextField nomField = new TextField();
        TextField prenomField = new TextField();
        TextField emailField = new TextField();
        
        // Logique pour activer/désactiver les champs selon le choix
        clientExistantRadio.setOnAction(e -> {
            clientExistantCombo.setDisable(false);
            // Masquer complètement les champs du nouveau client
            nomField.setVisible(false);
            prenomField.setVisible(false);
            emailField.setVisible(false);
            // Masquer aussi les labels
            grille.getChildren().stream()
                .filter(node -> node instanceof Label)
                .map(node -> (Label) node)
                .filter(label -> "Nom:".equals(label.getText()) || 
                               "Prénom:".equals(label.getText()) || 
                               "Email:".equals(label.getText()))
                .forEach(label -> label.setVisible(false));
        });
        
        nouveauClientRadio.setOnAction(e -> {
            clientExistantCombo.setDisable(true);
            clientExistantCombo.setValue(null);
            // Afficher les champs du nouveau client
            nomField.setVisible(true);
            prenomField.setVisible(true);
            emailField.setVisible(true);
            // Afficher aussi les labels
            grille.getChildren().stream()
                .filter(node -> node instanceof Label)
                .map(node -> (Label) node)
                .filter(label -> "Nom:".equals(label.getText()) || 
                               "Prénom:".equals(label.getText()) || 
                               "Email:".equals(label.getText()))
                .forEach(label -> label.setVisible(true));
        });
        
        // === SECTION RECHARGE ===
        Label rechargeSectionLabel = new Label("🎫 Détails de la Recharge");
        rechargeSectionLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #667eea;");
        
        // Choix entre Tramway et Bus
        ComboBox<String> categorieCombo = new ComboBox<>();
        categorieCombo.getItems().addAll("Tramway", "Bus");
        
        // Types automatiques pour Tramway
        ComboBox<String> typeCombo = new ComboBox<>();
        TextField montantField = new TextField();
        Spinner<Integer> quantiteSpinner = new Spinner<>(1, 10, 1);
        
        TextField carteField = new TextField();
        DatePicker datePicker = new DatePicker(LocalDate.now());

        // Logique pour changer les types selon la catégorie
        categorieCombo.setOnAction(e -> {
            String categorie = categorieCombo.getValue();
            typeCombo.getItems().clear();
            montantField.clear();
            
            if ("Tramway".equals(categorie)) {
                typeCombo.getItems().addAll("Etudiant", "Normal", "Salarie", "Hebdomadaire");
                montantField.setEditable(false);
            } else if ("Bus".equals(categorie)) {
                typeCombo.getItems().addAll("Standard");
                montantField.setEditable(true);
                quantiteSpinner.setVisible(false);
                quantiteSpinner.getValueFactory().setValue(1);
            }
        });
        
        // Calculer le montant total selon la quantité
        quantiteSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("Tramway".equals(categorieCombo.getValue()) && "Normal".equals(typeCombo.getValue())) {
                double montantUnitaire = 8.00;
                double montantTotal = montantUnitaire * newVal;
                montantField.setText(String.format("%.2f", montantTotal));
            }
        });

        // Ajout des éléments à la grille
        int row = 0;
        
        grille.add(clientSectionLabel, 0, row++, 2, 1);
        grille.add(clientChoixBox, 0, row++, 2, 1);
        
        grille.add(new Label("Client existant:"), 0, row);
        grille.add(clientExistantCombo, 1, row++);
        
        // Créer les labels pour pouvoir les contrôler
        Label nomLabel = new Label("Nom:");
        Label prenomLabel = new Label("Prénom:");
        Label emailLabel = new Label("Email:");
        
        grille.add(nomLabel, 0, row);
        grille.add(nomField, 1, row++);
        grille.add(prenomLabel, 0, row);
        grille.add(prenomField, 1, row++);
        grille.add(emailLabel, 0, row);
        grille.add(emailField, 1, row++);
        
        // Logique pour activer/désactiver les champs selon le choix
        clientExistantRadio.setOnAction(e -> {
            clientExistantCombo.setDisable(false);
            // Masquer complètement les champs du nouveau client
            nomLabel.setVisible(false);
            nomField.setVisible(false);
            prenomLabel.setVisible(false);
            prenomField.setVisible(false);
            emailLabel.setVisible(false);
            emailField.setVisible(false);
        });
        
        nouveauClientRadio.setOnAction(e -> {
            clientExistantCombo.setDisable(true);
            clientExistantCombo.setValue(null);
            // Afficher les champs du nouveau client
            nomLabel.setVisible(true);
            nomField.setVisible(true);
            prenomLabel.setVisible(true);
            prenomField.setVisible(true);
            emailLabel.setVisible(true);
            emailField.setVisible(true);
        });

        // Séparateur
        grille.add(rechargeSectionLabel, 0, row++, 2, 1);
        
        grille.add(new Label("Catégorie:"), 0, row);
        grille.add(categorieCombo, 1, row++);
        grille.add(new Label("Type:"), 0, row);
        grille.add(typeCombo, 1, row++);
        
        // Label et spinner pour quantité (seulement visible pour Normal)
        Label quantiteLabel = new Label("Nb Voyage:");
        grille.add(quantiteLabel, 0, row);
        grille.add(quantiteSpinner, 1, row++);
        
        // Masquer par défaut
        quantiteLabel.setVisible(false);
        quantiteSpinner.setVisible(false);
        
        grille.add(new Label("Montant (DH):"), 0, row);
        grille.add(montantField, 1, row++);
        grille.add(new Label("N° Carte:"), 0, row);
        grille.add(carteField, 1, row++);
        grille.add(new Label("Date:"), 0, row);
        grille.add(datePicker, 1, row++);
        
        // Modifier la logique pour afficher/masquer le label aussi
        typeCombo.setOnAction(e -> {
            if ("Tramway".equals(categorieCombo.getValue())) {
                String type = typeCombo.getValue();
                if ("Etudiant".equals(type)) {
                    montantField.setText("150");
                    quantiteLabel.setVisible(false);
                    quantiteSpinner.setVisible(false);
                    quantiteSpinner.getValueFactory().setValue(1);
                } else if ("Normal".equals(type)) {
                    montantField.setText("8.00");
                    quantiteLabel.setVisible(true);
                    quantiteSpinner.setVisible(true);
                } else if ("Salarie".equals(type)) {
                    montantField.setText("230");
                    quantiteLabel.setVisible(false);
                    quantiteSpinner.setVisible(false);
                    quantiteSpinner.getValueFactory().setValue(1);
                } else if ("Hebdomadaire".equals(type)) {
                    montantField.setText("60.00");
                    quantiteLabel.setVisible(false);
                    quantiteSpinner.setVisible(false);
                    quantiteSpinner.getValueFactory().setValue(1);
                }
            }
        });

        contenu.getChildren().addAll(titre, grille);
        dialog.getDialogPane().setContent(contenu);

        dialog.setResultConverter(bouton -> {
            if (bouton == btnOk) {
                // Validation selon le type de client choisi
                Client client = null;
                
                if (clientExistantRadio.isSelected()) {
                    // Client existant sélectionné
                    if (clientExistantCombo.getValue() == null) {
                        montrerErreur("Erreur", "Veuillez sélectionner un client existant");
                        return null;
                    }
                    client = clientExistantCombo.getValue();
                } else {
                    // Nouveau client
                    if (nomField.getText().isEmpty() || prenomField.getText().isEmpty() ||
                        emailField.getText().isEmpty()) {
                        montrerErreur("Erreur", "Veuillez remplir tous les champs du nouveau client");
                        return null;
                    }
                    
                    // Créer un numéro de téléphone fictif pour éviter les erreurs
                    String telephoneFictif = "0600000000";
                    
                    client = obtenirClient(nomField.getText(), prenomField.getText(), 
                                          emailField.getText(), telephoneFictif);
                    if (client == null) {
                        montrerErreur("Erreur", "Impossible de créer le client");
                        return null;
                    }
                }
                
                // Validation des champs de recharge
                if (categorieCombo.getValue() == null || typeCombo.getValue() == null || 
                    montantField.getText().isEmpty()) {
                    montrerErreur("Erreur", "Veuillez remplir tous les champs de recharge");
                    return null;
                }

                double montant;
                try {
                    montant = Double.parseDouble(montantField.getText());
                    if (montant <= 0) {
                        montrerErreur("Erreur", "Le montant doit être positif");
                        return null;
                    }
                } catch (NumberFormatException e) {
                    montrerErreur("Erreur", "Montant invalide");
                    return null;
                }

                TypeRechargeDAO typeDao = new TypeRechargeDAO();
                List<TypeRecharge> types = typeDao.getTypesParCategorieEtType(
                    categorieCombo.getValue(), typeCombo.getValue());

                Integer typeId = null;
                if (!types.isEmpty()) {
                    typeId = types.get(0).getId();
                } else {
                    montrerErreur("Erreur", "Aucun type de recharge trouvé pour " + 
                                 categorieCombo.getValue() + " - " + typeCombo.getValue());
                    return null;
                }

                Recharge recharge = new Recharge();
                recharge.setClientId(client.getId());
                recharge.setTypeRechargeId(typeId);
                recharge.setNumeroCarte(carteField.getText());
                recharge.setMontant(montant);
                recharge.setDateRecharge(datePicker.getValue());
                recharge.setReference("RECH-TB-" + System.currentTimeMillis());
                recharge.setStatut(Recharge.Statut.EFFECTUEE);

                return recharge;
            }
            return null;
        });

        return dialog;
    }

    private Dialog<Recharge> creerDialogTelephone() {
        Dialog<Recharge> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle Recharge Téléphone");

        ButtonType btnOk = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        VBox contenu = new VBox(15);
        contenu.setPadding(new Insets(20));

        Label titre = new Label("📱 Recharge Téléphone");
        titre.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);

        // === SECTION CLIENT ===
        Label clientSectionLabel = new Label("👤 Informations Client");
        clientSectionLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #667eea;");
        
        // Choix entre client existant ou nouveau
        RadioButton clientExistantRadio = new RadioButton("Client existant");
        RadioButton nouveauClientRadio = new RadioButton("Nouveau client");
        ToggleGroup clientToggleGroup = new ToggleGroup();
        clientExistantRadio.setToggleGroup(clientToggleGroup);
        nouveauClientRadio.setToggleGroup(clientToggleGroup);
        nouveauClientRadio.setSelected(true); // Par défaut nouveau client
        
        HBox clientChoixBox = new HBox(20);
        clientChoixBox.getChildren().addAll(clientExistantRadio, nouveauClientRadio);
        
        // ComboBox pour clients existants
        ComboBox<Client> clientExistantCombo = new ComboBox<>();
        clientExistantCombo.getItems().addAll(serviceClient.getTousLesClients());
        clientExistantCombo.setConverter(new javafx.util.StringConverter<Client>() {
            @Override
            public String toString(Client client) {
                return client != null ? client.getNomComplet() + " - " + client.getTelephone() : "";
            }
            @Override
            public Client fromString(String string) {
                return null;
            }
        });
        clientExistantCombo.setDisable(true); // Désactivé par défaut
        
        // Champs pour nouveau client
        TextField nomField = new TextField();
        TextField prenomField = new TextField();
        TextField emailField = new TextField();
        TextField telField = new TextField();
        
        // Logique pour activer/désactiver les champs selon le choix
        clientExistantRadio.setOnAction(e -> {
            clientExistantCombo.setDisable(false);
            // Masquer complètement les champs du nouveau client
            nomField.setVisible(false);
            prenomField.setVisible(false);
            emailField.setVisible(false);
            telField.setVisible(false);
            // Masquer aussi les labels
            grille.getChildren().stream()
                .filter(node -> node instanceof Label)
                .map(node -> (Label) node)
                .filter(label -> "Nom:".equals(label.getText()) || 
                               "Prénom:".equals(label.getText()) || 
                               "Email:".equals(label.getText()) ||
                               "Téléphone:".equals(label.getText()))
                .forEach(label -> label.setVisible(false));
        });
        
        nouveauClientRadio.setOnAction(e -> {
            clientExistantCombo.setDisable(true);
            clientExistantCombo.setValue(null);
            // Afficher les champs du nouveau client
            nomField.setVisible(true);
            prenomField.setVisible(true);
            emailField.setVisible(true);
            telField.setVisible(true);
            // Afficher aussi les labels
            grille.getChildren().stream()
                .filter(node -> node instanceof Label)
                .map(node -> (Label) node)
                .filter(label -> "Nom:".equals(label.getText()) || 
                               "Prénom:".equals(label.getText()) || 
                               "Email:".equals(label.getText()) ||
                               "Téléphone:".equals(label.getText()))
                .forEach(label -> label.setVisible(true));
        });
        
        // === SECTION RECHARGE ===
        Label rechargeSectionLabel = new Label("📱 Détails de la Recharge");
        rechargeSectionLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #667eea;");
        
        ComboBox<String> operateurCombo = new ComboBox<>();
        operateurCombo.getItems().addAll("Maroc Telecom", "Orange", "Inwi");
        ComboBox<Double> montantCombo = new ComboBox<>();
        montantCombo.getItems().addAll(10.0, 20.0, 30.0, 50.0, 100.0, 200.0);
        DatePicker datePicker = new DatePicker(LocalDate.now());

        // Ajout des éléments à la grille
        int row = 0;
        
        grille.add(clientSectionLabel, 0, row++, 2, 1);
        grille.add(clientChoixBox, 0, row++, 2, 1);
        
        grille.add(new Label("Client existant:"), 0, row);
        grille.add(clientExistantCombo, 1, row++);
        
        // Créer les labels pour pouvoir les contrôler
        Label nomLabel = new Label("Nom:");
        Label prenomLabel = new Label("Prénom:");
        Label emailLabel = new Label("Email:");
        Label telLabel = new Label("Téléphone:");
        
        grille.add(nomLabel, 0, row);
        grille.add(nomField, 1, row++);
        grille.add(prenomLabel, 0, row);
        grille.add(prenomField, 1, row++);
        grille.add(emailLabel, 0, row);
        grille.add(emailField, 1, row++);
        grille.add(telLabel, 0, row);
        grille.add(telField, 1, row++);
        
        // Logique pour activer/désactiver les champs selon le choix
        clientExistantRadio.setOnAction(e -> {
            clientExistantCombo.setDisable(false);
            // Masquer complètement les champs du nouveau client
            nomLabel.setVisible(false);
            nomField.setVisible(false);
            prenomLabel.setVisible(false);
            prenomField.setVisible(false);
            emailLabel.setVisible(false);
            emailField.setVisible(false);
            telLabel.setVisible(false);
            telField.setVisible(false);
        });
        
        nouveauClientRadio.setOnAction(e -> {
            clientExistantCombo.setDisable(true);
            clientExistantCombo.setValue(null);
            // Afficher les champs du nouveau client
            nomLabel.setVisible(true);
            nomField.setVisible(true);
            prenomLabel.setVisible(true);
            prenomField.setVisible(true);
            emailLabel.setVisible(true);
            emailField.setVisible(true);
            telLabel.setVisible(true);
            telField.setVisible(true);
        });
        
        // Séparateur
        grille.add(rechargeSectionLabel, 0, row++, 2, 1);
        
        grille.add(new Label("Opérateur:"), 0, row);
        grille.add(operateurCombo, 1, row++);
        grille.add(new Label("Montant:"), 0, row);
        grille.add(montantCombo, 1, row++);
        grille.add(new Label("Date:"), 0, row);
        grille.add(datePicker, 1, row++);

        contenu.getChildren().addAll(titre, grille);
        dialog.getDialogPane().setContent(contenu);

        dialog.setResultConverter(bouton -> {
            if (bouton == btnOk) {
                // Validation selon le type de client choisi
                Client client = null;
                String numeroTelephone = "";
                
                if (clientExistantRadio.isSelected()) {
                    // Client existant sélectionné
                    if (clientExistantCombo.getValue() == null) {
                        montrerErreur("Erreur", "Veuillez sélectionner un client existant");
                        return null;
                    }
                    client = clientExistantCombo.getValue();
                    numeroTelephone = client.getTelephone(); // Utiliser le téléphone du client existant
                } else {
                    // Nouveau client
                    if (nomField.getText().isEmpty() || prenomField.getText().isEmpty() ||
                        emailField.getText().isEmpty() || telField.getText().isEmpty()) {
                        montrerErreur("Erreur", "Veuillez remplir tous les champs du nouveau client");
                        return null;
                    }
                    
                    client = obtenirClient(nomField.getText(), prenomField.getText(), 
                                          emailField.getText(), telField.getText());
                    if (client == null) {
                        montrerErreur("Erreur", "Impossible de créer le client");
                        return null;
                    }
                    numeroTelephone = telField.getText();
                }
                
                // Validation des champs de recharge
                if (operateurCombo.getValue() == null || montantCombo.getValue() == null) {
                    montrerErreur("Erreur", "Veuillez remplir tous les champs de recharge");
                    return null;
                }

                TypeRechargeDAO typeDao = new TypeRechargeDAO();
                List<TypeRecharge> types = typeDao.getRechargesTelephoneParOperateur(operateurCombo.getValue());

                Integer typeId = null;
                Double montant = montantCombo.getValue();
                
                // Chercher le type de recharge correspondant
                for (TypeRecharge tr : types) {
                    if (tr.getMontant().equals(montant)) {
                        typeId = tr.getId();
                        break;
                    }
                }
                
                // Si aucun type trouvé, créer un type de recharge générique
                if (typeId == null) {
                    TypeRecharge nouveauType = new TypeRecharge();
                    nouveauType.setCategorie("Telephone");
                    nouveauType.setOperateur(operateurCombo.getValue());
                    nouveauType.setDescription("Recharge " + operateurCombo.getValue() + " " + montant + " DH");
                    nouveauType.setMontant(montant);
                    nouveauType.setActif(true);
                    
                    // Essayer d'ajouter le nouveau type
                    if (typeDao.ajouterTypeRecharge(nouveauType)) {
                        typeId = nouveauType.getId();
                    } else {
                        // Si l'ajout échoue, utiliser un ID par défaut sûr
                        // Chercher n'importe quel type de recharge téléphone existant
                        List<TypeRecharge> tousTypes = typeDao.getTousLesTypes();
                        for (TypeRecharge tr : tousTypes) {
                            if ("Telephone".equals(tr.getCategorie())) {
                                typeId = tr.getId();
                                break;
                            }
                        }
                        
                        if (typeId == null) {
                            montrerErreur("Erreur", "Impossible de créer ou trouver un type de recharge téléphone valide");
                            return null;
                        }
                    }
                }

                Recharge recharge = new Recharge();
                recharge.setClientId(client.getId());
                recharge.setTypeRechargeId(typeId);
                recharge.setNumeroTelephone(numeroTelephone);
                recharge.setMontant(montant);
                recharge.setDateRecharge(datePicker.getValue());
                recharge.setReference("RECH-TEL-" + System.currentTimeMillis());
                recharge.setStatut(Recharge.Statut.EFFECTUEE);

                return recharge;
            }
            return null;
        });

        return dialog;
    }

    private void afficherDetails(Recharge recharge) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails de la Recharge");
        alert.setHeaderText("Référence: " + recharge.getReference());
        
        String details = String.format(
            "Client: %s\nMontant: %.2f DH\nDate: %s\nStatut: %s",
            recharge.getClientNom(),
            recharge.getMontant(),
            recharge.getDateRecharge().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            recharge.getStatut().getLibelle()
        );
        
        alert.setContentText(details);
        alert.showAndWait();
    }

    private void montrerSucces(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void montrerErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Génère un ticket tramway et l'affiche directement
     */
    private void genererEtAfficherTicketTramway(Recharge recharge) {
        try {
            // Créer le nom du fichier ticket temporaire
            String nomFichier = "ticket_tramway_" + recharge.getReference() + ".pdf";
            String cheminTicket = System.getProperty("java.io.tmpdir") + "/" + nomFichier;
            
            // Récupérer les informations nécessaires
            String nomClient = recharge.getClientNom();
            String typeRecharge = (recharge.getTypeRecharge() != null) ? 
                                recharge.getTypeRecharge().getDescription() : "Tramway/Bus";
            String numeroCarte = recharge.getNumeroCarte();
            
            // Générer le ticket
            boolean ticketGenere = TicketGenerator.genererTicketTramway(
                nomClient, typeRecharge, recharge.getMontant(), 
                numeroCarte, recharge.getReference(), cheminTicket
            );
            
            if (ticketGenere) {
                // Ouvrir directement le ticket
                ouvrirFichier(cheminTicket);
            } else {
                montrerErreur("Erreur", "Impossible de générer le ticket");
            }
            
        } catch (Exception e) {
            System.err.println("Erreur génération ticket tramway: " + e.getMessage());
            montrerErreur("Erreur", "Erreur lors de la génération du ticket");
        }
    }

    /**
     * Génère un ticket téléphone et l'affiche directement
     */
    private void genererEtAfficherTicketTelephone(Recharge recharge) {
        try {
            // Créer le nom du fichier ticket temporaire
            String nomFichier = "ticket_telephone_" + recharge.getReference() + ".pdf";
            String cheminTicket = System.getProperty("java.io.tmpdir") + "/" + nomFichier;
            
            // Récupérer les informations nécessaires
            String nomClient = recharge.getClientNom();
            String operateur = (recharge.getTypeRecharge() != null) ? 
                             recharge.getTypeRecharge().getOperateur() : "Opérateur";
            String numeroTelephone = recharge.getNumeroTelephone();
            
            // Générer le ticket
            boolean ticketGenere = TicketGenerator.genererTicketTelephone(
                nomClient, operateur, recharge.getMontant(), 
                numeroTelephone, recharge.getReference(), cheminTicket
            );
            
            if (ticketGenere) {
                // Ouvrir directement le ticket
                ouvrirFichier(cheminTicket);
            } else {
                montrerErreur("Erreur", "Impossible de générer le ticket");
            }
            
        } catch (Exception e) {
            System.err.println("Erreur génération ticket téléphone: " + e.getMessage());
            montrerErreur("Erreur", "Erreur lors de la génération du ticket");
        }
    }

    /**
     * Ouvre un fichier avec l'application par défaut du système
     */
    private void ouvrirFichier(String cheminFichier) {
        try {
            java.awt.Desktop desktop = java.awt.Desktop.getDesktop();
            java.io.File fichier = new java.io.File(cheminFichier);
            if (fichier.exists()) {
                desktop.open(fichier);
        // System.out.println("Ticket ouvert: " + cheminFichier);
            } else {
                montrerErreur("Erreur", "Le fichier ticket n'existe pas");
            }
        } catch (Exception e) {
            System.err.println("Erreur ouverture fichier: " + e.getMessage());
            montrerErreur("Erreur", "Impossible d'ouvrir le ticket");
        }
    }
}