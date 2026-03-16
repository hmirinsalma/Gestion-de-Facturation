package com.facturix.facturixapp.controller;

import com.facturix.facturixapp.service.ClientService;
import com.facturix.facturixapp.dao.ContratDAO;
import com.facturix.facturixapp.dao.PaiementDAO;
import com.facturix.facturixapp.dao.TypeAbonnementDAO;
import com.facturix.facturixapp.model.Client;
import com.facturix.facturixapp.model.Contrat;
import com.facturix.facturixapp.model.Paiement;
import com.facturix.facturixapp.model.TypeAbonnement;
import com.facturix.facturixapp.util.PDFGenerator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;
import javafx.scene.layout.GridPane;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;


public class ContratController implements Initializable {

    // Champs de recherche et filtres
    @FXML private TextField rechercheField;
    @FXML private ComboBox<String> filtreStatutCombo;
    @FXML private ComboBox<String> filtreOperateurCombo;
    
    // Boutons d'action
    @FXML private Button btnAjouter;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;
    @FXML private Button btnVoirDetails;
    @FXML private Button btnPayer;
    @FXML private Button btnTelechargerPDF;
    
    // Tableau des contrats
    @FXML private TableView<Contrat> tableContrats;
    
    // Colonnes du tableau
    @FXML private TableColumn<Contrat, String> colClient;
    @FXML private TableColumn<Contrat, String> colOperateur;
    @FXML private TableColumn<Contrat, String> colForfait;
    @FXML private TableColumn<Contrat, String> colTelephone;
    @FXML private TableColumn<Contrat, String> colDateDebut;
    @FXML private TableColumn<Contrat, String> colDateFin;
    @FXML private TableColumn<Contrat, String> colStatut;
    
    // Labels pour les statistiques - SUPPRIMÉS
    // @FXML private Label totalContratsLabel;
    // @FXML private Label contratsActifsLabel;
    // @FXML private Label contratsExpiresLabel;
    @FXML private Label statusLabel;

    // Services et DAO
    private ClientService serviceClient;
    private ContratDAO daoContrat;
    private TypeAbonnementDAO daoTypeAbonnement;
    private PaiementDAO daoPaiement; // Temporaire jusqu'à création du service
    private ObservableList<Contrat> contratsObservableList;
    private FilteredList<Contrat> contratsFiltered;
    private DateTimeFormatter formatDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        serviceClient = new ClientService();
        daoContrat = new ContratDAO();
        daoTypeAbonnement = new TypeAbonnementDAO();
        daoPaiement = new PaiementDAO(); // Temporaire

        preparerTable();
        preparerFiltres();
        chargerContrats();
        preparerEcouteurs();
        mettreAJourStatistiques();
        
        // FORCER LE STYLE DES CELLULES APRÈS INITIALISATION
        forcerStyleTableau();
    }
    
    private void forcerStyleTableau() {
        // SOLUTION ULTRA-AGRESSIVE POUR FORCER LA VISIBILITÉ DU TEXTE
        javafx.application.Platform.runLater(() -> {
            // 1. Forcer le style sur les lignes
            tableContrats.setRowFactory(tv -> {
                TableRow<Contrat> row = new TableRow<Contrat>() {
                    @Override
                    protected void updateItem(Contrat item, boolean empty) {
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
            tableContrats.refresh();
            
            // 3. Appliquer le style après un délai supplémentaire
            javafx.application.Platform.runLater(() -> {
                tableContrats.refresh();
            });
        });
    }

    // Préparer les colonnes du tableau
    private void preparerTable() {
        colClient.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getClientNom()));
        
        // FORCER LA COULEUR DU TEXTE AVEC MÉTHODE ULTRA-AGRESSIVE
        colClient.setCellFactory(column -> {
            return new TableCell<Contrat, String>() {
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

        colOperateur.setCellValueFactory(cellData -> {
            TypeAbonnement type = cellData.getValue().getTypeAbonnement();
            return new SimpleStringProperty(type != null ? type.getOperateur() : "");
        });
        
        colOperateur.setCellFactory(column -> {
            return new TableCell<Contrat, String>() {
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

        colForfait.setCellValueFactory(cellData -> {
            TypeAbonnement type = cellData.getValue().getTypeAbonnement();
            return new SimpleStringProperty(type != null ? type.getNom() : "");
        });
        
        colForfait.setCellFactory(column -> {
            return new TableCell<Contrat, String>() {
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

        colTelephone.setCellValueFactory(new PropertyValueFactory<>("numeroTelephone"));
        
        colTelephone.setCellFactory(column -> {
            return new TableCell<Contrat, String>() {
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

        colDateDebut.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDateDebut().format(formatDate)));
        
        colDateDebut.setCellFactory(column -> {
            return new TableCell<Contrat, String>() {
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

        colDateFin.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDateFin().format(formatDate)));
        
        colDateFin.setCellFactory(column -> {
            return new TableCell<Contrat, String>() {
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

        // Afficher le statut avec des couleurs
        colStatut.setCellFactory(column -> new TableCell<Contrat, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Contrat contrat = getTableRow().getItem();
                    Label badge = new Label(contrat.getStatut().getLibelle());
                    badge.setStyle(String.format(
                            "-fx-background-color: %s; -fx-text-fill: white; " +
                                    "-fx-padding: 5 10; -fx-background-radius: 12; -fx-font-size: 11px; -fx-font-weight: 600;",
                            contrat.getStatut() == Contrat.Statut.ACTIF ? "#48bb78" :
                                    contrat.getStatut() == Contrat.Statut.EXPIRE ? "#f56565" : "#ed8936"
                    ));
                    setGraphic(badge);
                }
            }
        });
        
        // FORCER AUSSI AU NIVEAU DU TABLEAU ENTIER
        tableContrats.setStyle("-fx-text-fill: black; -fx-font-size: 16px; -fx-font-weight: bold;");
    }

    // Préparer les filtres de recherche
    private void preparerFiltres() {
        filtreStatutCombo.setItems(FXCollections.observableArrayList(
                "Tous les statuts", "Actif", "Expiré", "Suspendu"
        ));
        filtreStatutCombo.setValue("Tous les statuts");

        filtreOperateurCombo.setItems(FXCollections.observableArrayList(
                "Tous les opérateurs", "Maroc Telecom", "Orange Maroc", "Inwi"
        ));
        filtreOperateurCombo.setValue("Tous les opérateurs");
    }

    // Préparer les écouteurs d'événements
    private void preparerEcouteurs() {
        tableContrats.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean selectionne = newSelection != null;
            boolean estActif = newSelection != null && newSelection.getStatut() == Contrat.Statut.ACTIF;
            
            btnModifier.setDisable(!selectionne);
            btnVoirDetails.setDisable(!selectionne);
            btnSupprimer.setDisable(!selectionne);
            btnPayer.setDisable(!selectionne || !estActif);
            btnTelechargerPDF.setDisable(!selectionne || !estActif); // PDF seulement pour abonnements actifs
        });

        rechercheField.textProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());
        filtreStatutCombo.valueProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());
        filtreOperateurCombo.valueProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());
    }

    // Charger tous les contrats depuis la base
    private void chargerContrats() {
        List<Contrat> contrats = daoContrat.getTousLesContrats();
        
        // Supprimer TOUS les doublons - même nom, téléphone, dates
        List<Contrat> contratsSansDoublons = new ArrayList<>();
        Set<String> contratsVus = new HashSet<>();
        
        for (Contrat contrat : contrats) {
            // Créer une clé unique avec gestion des valeurs nulles
            String clientNom = (contrat.getClientNom() != null) ? contrat.getClientNom().trim() : "null";
            String telephone = (contrat.getNumeroTelephone() != null) ? contrat.getNumeroTelephone().trim() : "null";
            String dateDebut = (contrat.getDateDebut() != null) ? contrat.getDateDebut().toString() : "null";
            String operateur = (contrat.getTypeAbonnement() != null && contrat.getTypeAbonnement().getOperateur() != null) 
                              ? contrat.getTypeAbonnement().getOperateur().trim() : "null";
            
            String cleUnique = clientNom + "_" + telephone + "_" + dateDebut + "_" + operateur;
            
            if (!contratsVus.contains(cleUnique)) {
                contratsVus.add(cleUnique);
                contratsSansDoublons.add(contrat);
            }
        }
        
        contratsObservableList = FXCollections.observableArrayList(contratsSansDoublons);
        contratsFiltered = new FilteredList<>(contratsObservableList, p -> true);
        tableContrats.setItems(contratsFiltered);

        mettreAJourStatus("Total: " + contratsSansDoublons.size() + " abonnement(s)");
        mettreAJourStatistiques();
    }

    // Appliquer les filtres de recherche
    private void appliquerFiltres() {
        contratsFiltered.setPredicate(contrat -> {
            String recherche = rechercheField.getText().toLowerCase();
            String statut = filtreStatutCombo.getValue();
            String operateur = filtreOperateurCombo.getValue();

            boolean matchRecherche = recherche.isEmpty() ||
                    contrat.getClientNom().toLowerCase().contains(recherche) ||
                    contrat.getNumeroTelephone().toLowerCase().contains(recherche) ||
                    (contrat.getTypeAbonnement() != null &&
                            contrat.getTypeAbonnement().getNom().toLowerCase().contains(recherche));

            boolean matchStatut = statut.equals("Tous les statuts") ||
                    contrat.getStatut().getLibelle().equals(statut);

            boolean matchOperateur = operateur.equals("Tous les opérateurs") ||
                    (contrat.getTypeAbonnement() != null &&
                            contrat.getTypeAbonnement().getOperateur().equals(operateur));

            return matchRecherche && matchStatut && matchOperateur;
        });

        mettreAJourStatus(contratsFiltered.size() + " résultat(s)");
    }

    // Ajouter un nouveau contrat
    @FXML
    private void ajouterContrat() {
        Dialog<Contrat> dialog = creerDialogContrat(null);
        Optional<Contrat> resultat = dialog.showAndWait();

        resultat.ifPresent(contrat -> {
            if (daoContrat.ajouterContrat(contrat)) {
                // Utilisation temporaire du DAO car getContratParId n'existe pas encore dans le service
                ContratDAO tempDAO = new ContratDAO();
                Contrat contratComplet = tempDAO.getContratParId(contrat.getId());
                contratsObservableList.add(contratComplet);
                mettreAJourStatistiques();
                afficherSucces("Abonnement créé avec succès !");
                tableContrats.getSelectionModel().select(contratComplet);
            } else {
                afficherErreur("Erreur", "Impossible de créer l'abonnement");
            }
        });
    }

    // Modifier le contrat sélectionné
    @FXML
    private void modifierContrat() {
        Contrat contratSelectionne = tableContrats.getSelectionModel().getSelectedItem();
        if (contratSelectionne == null) return;

        Dialog<Contrat> dialog = creerDialogContrat(contratSelectionne);
        Optional<Contrat> resultat = dialog.showAndWait();

        resultat.ifPresent(contrat -> {
            if (daoContrat.modifierContrat(contrat)) {
                ContratDAO tempDAO = new ContratDAO();
                Contrat contratMisAJour = tempDAO.getContratParId(contrat.getId());
                int index = contratsObservableList.indexOf(contratSelectionne);
                contratsObservableList.set(index, contratMisAJour);
                tableContrats.refresh();
                mettreAJourStatistiques();
                afficherSucces("Abonnement modifié avec succès !");
            } else {
                afficherErreur("Erreur", "Impossible de modifier l'abonnement");
            }
        });
    }

    // Supprimer le contrat sélectionné
    @FXML
    private void supprimerContrat() {
        Contrat contratSelectionne = tableContrats.getSelectionModel().getSelectedItem();
        if (contratSelectionne == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer l'abonnement");
        confirmation.setContentText(String.format(
                "Êtes-vous sûr de vouloir supprimer l'abonnement de %s ?\n\n" +
                        "Ceci supprimera également tous les paiements associés.",
                contratSelectionne.getClientNom()
        ));

        Optional<ButtonType> resultat = confirmation.showAndWait();
        if (resultat.isPresent() && resultat.get() == ButtonType.OK) {
            if (daoContrat.supprimerContrat(contratSelectionne.getId())) {
                contratsObservableList.remove(contratSelectionne);
                mettreAJourStatistiques();
                afficherSucces("Abonnement supprimé avec succès");
            } else {
                afficherErreur("Erreur", "Impossible de supprimer l'abonnement");
            }
        }
    }

    // Payer l'abonnement sélectionné
    @FXML
    private void payerAbonnement() {
        Contrat contratSelectionne = tableContrats.getSelectionModel().getSelectedItem();
        if (contratSelectionne == null || contratSelectionne.getStatut() != Contrat.Statut.ACTIF) return;

        Dialog<Paiement> dialog = new Dialog<>();
        dialog.setTitle("Enregistrer un paiement");
        dialog.setHeaderText("Paiement de l'abonnement de " + contratSelectionne.getClientNom());

        ButtonType btnValider = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label infoLabel = new Label(String.format(
                "Forfait: %s\nMontant: %.2f DH",
                contratSelectionne.getTypeAbonnement().getNom(),
                contratSelectionne.getTypeAbonnement().getPrix()
        ));
        infoLabel.setStyle("-fx-font-size: 13px;");

        DatePicker datePaiementPicker = new DatePicker(LocalDate.now());
        TextField referenceField = new TextField();
        referenceField.setPromptText("Référence de paiement (optionnel)");

        content.getChildren().addAll(
                infoLabel,
                new Label("Date de paiement:"),
                datePaiementPicker,
                new Label("Référence:"),
                referenceField
        );

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnValider) {
                Paiement paiement = new Paiement();
                paiement.setContratId(contratSelectionne.getId());
                paiement.setMontant(contratSelectionne.getTypeAbonnement().getPrix());
                paiement.setDatePaiement(datePaiementPicker.getValue());
                paiement.setReference(referenceField.getText().trim());
                paiement.setStatut(Paiement.Statut.PAYE);
                return paiement;
            }
            return null;
        });

        Optional<Paiement> resultat = dialog.showAndWait();
        resultat.ifPresent(paiement -> {
            if (daoPaiement.ajouterPaiement(paiement)) {
                afficherSucces("Paiement enregistré avec succès !");
                mettreAJourStatistiques();
            } else {
                afficherErreur("Erreur", "Impossible d'enregistrer le paiement");
            }
        });
    }

    // Créer la fenêtre pour ajouter/modifier un contrat
    private Dialog<Contrat> creerDialogContrat(Contrat contrat) {
        Dialog<Contrat> dialog = new Dialog<>();
        dialog.setTitle(contrat == null ? "Nouvel Abonnement" : "Modifier l'Abonnement");
        dialog.setHeaderText(contrat == null ? "Souscrire à un nouvel abonnement" : "Modification de l'abonnement #" + contrat.getId());

        ButtonType btnValider = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        int row = 0;

        // Client
        ComboBox<Client> clientCombo = new ComboBox<>();
        List<Client> clients = serviceClient.getTousLesClients();

        // Filtrer les clients qui n'ont PAS déjà un abonnement actif (sauf si modification)
        List<Client> clientsDisponibles = clients.stream()
                .filter(c -> {
                    if (contrat != null && c.getId().equals(contrat.getClientId())) {
                        return true; // Le client actuel reste sélectionnable en modification
                    }
                    return !serviceClient.clientADejaUnAbonnementActif(c.getId());
                })
                .collect(Collectors.toList());

        clientCombo.getItems().addAll(clientsDisponibles);

        if (contrat != null) {
            Client clientActuel = clientsDisponibles.stream()
                    .filter(c -> c.getId().equals(contrat.getClientId()))
                    .findFirst().orElse(null);
            clientCombo.setValue(clientActuel);
        }

        clientCombo.setConverter(new javafx.util.StringConverter<Client>() {
            @Override
            public String toString(Client client) {
                return client != null ? client.getNomComplet() : "";
            }
            @Override
            public Client fromString(String string) {
                return null;
            }
        });

        grid.add(new Label("Client:"), 0, row);
        grid.add(clientCombo, 1, row);

        // Message si aucun client disponible
        if (clientsDisponibles.isEmpty()) {
            row++;
            Label messageAucunClient = new Label("⚠️ Tous les clients ont déjà un abonnement actif");
            messageAucunClient.setStyle("-fx-text-fill: #e53e3e; -fx-font-size: 12px; -fx-font-weight: bold;");
            grid.add(messageAucunClient, 0, row, 2, 1);
        }

        // Numéro de téléphone (automatique depuis le client)
        row++;
        TextField numeroTelephoneField = new TextField();
        numeroTelephoneField.setEditable(false); // Non modifiable
        numeroTelephoneField.setStyle("-fx-background-color: #f7fafc; -fx-opacity: 1.0;");
        numeroTelephoneField.setPromptText("Sélectionnez d'abord un client");
        if (contrat != null) {
            numeroTelephoneField.setText(contrat.getNumeroTelephone());
        }

        // Listener pour mettre à jour le numéro quand on change de client
        clientCombo.valueProperty().addListener((obs, oldClient, newClient) -> {
            if (newClient != null) {
                numeroTelephoneField.setText(newClient.getTelephone());
            } else {
                numeroTelephoneField.setText("");
            }
        });

        // Si modification, charger le numéro du client actuel
        if (contrat != null && clientCombo.getValue() != null) {
            numeroTelephoneField.setText(clientCombo.getValue().getTelephone());
        }

        grid.add(new Label("Numéro de téléphone:"), 0, row);
        grid.add(numeroTelephoneField, 1, row);

        // Opérateur
        row++;
        ComboBox<String> operateurCombo = new ComboBox<>();
        operateurCombo.getItems().addAll("Maroc Telecom", "Orange ", "Inwi");
        if (contrat != null && contrat.getTypeAbonnement() != null) {
            operateurCombo.setValue(contrat.getTypeAbonnement().getOperateur());
        } else {
            operateurCombo.setValue("Maroc Telecom");
        }

        grid.add(new Label("Opérateur:"), 0, row);
        grid.add(operateurCombo, 1, row);

        // Type d'abonnement (dépend de l'opérateur)
        row++;
        ComboBox<TypeAbonnement> typeAbonnementCombo = new ComboBox<>();

        operateurCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                List<TypeAbonnement> types = daoTypeAbonnement.getTypesAbonnementParOperateur(newVal);
                typeAbonnementCombo.getItems().clear();
                typeAbonnementCombo.getItems().addAll(types);
                if (!types.isEmpty()) {
                    typeAbonnementCombo.setValue(types.get(0));
                }
            }
        });

        if (contrat != null && contrat.getTypeAbonnement() != null) {
            List<TypeAbonnement> types = daoTypeAbonnement.getTypesAbonnementParOperateur(contrat.getTypeAbonnement().getOperateur());
            typeAbonnementCombo.getItems().addAll(types);
            TypeAbonnement typeActuel = types.stream()
                    .filter(t -> t.getId().equals(contrat.getTypeAbonnementId()))
                    .findFirst().orElse(null);
            typeAbonnementCombo.setValue(typeActuel);
        } else {
            List<TypeAbonnement> types = daoTypeAbonnement.getTypesAbonnementParOperateur("Maroc Telecom");
            typeAbonnementCombo.getItems().addAll(types);
            if (!types.isEmpty()) {
                typeAbonnementCombo.setValue(types.get(0));
            }
        }

        typeAbonnementCombo.setConverter(new javafx.util.StringConverter<TypeAbonnement>() {
            @Override
            public String toString(TypeAbonnement type) {
                return type != null ? type.getNom() + " - " + type.getPrix() + " DH/mois" : "";
            }
            @Override
            public TypeAbonnement fromString(String string) {
                return null;
            }
        });

        grid.add(new Label("Forfait:"), 0, row);
        grid.add(typeAbonnementCombo, 1, row);

        // Date de début
        row++;
        DatePicker dateDebutPicker = new DatePicker(
                contrat != null ? contrat.getDateDebut() : LocalDate.now()
        );
        grid.add(new Label("Date de début:"), 0, row);
        grid.add(dateDebutPicker, 1, row);

        // Durée en mois
        row++;
        Spinner<Integer> dureeSpinner = new Spinner<>(1, 24, contrat != null ? contrat.getDureeEnMois() : 12);
        dureeSpinner.setEditable(true);
        grid.add(new Label("Durée (mois):"), 0, row);
        grid.add(dureeSpinner, 1, row);

        // Statut
        row++;
        ComboBox<Contrat.Statut> statutCombo = new ComboBox<>();
        statutCombo.getItems().addAll(Contrat.Statut.values());
        statutCombo.setValue(contrat != null ? contrat.getStatut() : Contrat.Statut.ACTIF);
        grid.add(new Label("Statut:"), 0, row);
        grid.add(statutCombo, 1, row);

        // Notes
        row++;
        TextArea notesArea = new TextArea(contrat != null ? contrat.getNotes() : "");
        notesArea.setPrefRowCount(2);
        notesArea.setPromptText("Notes optionnelles...");
        grid.add(new Label("Notes:"), 0, row);
        grid.add(notesArea, 1, row);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnValider) {
                try {
                    if (clientCombo.getValue() == null) {
                        afficherErreur("Erreur", "Veuillez sélectionner un client");
                        return null;
                    }
                    if (typeAbonnementCombo.getValue() == null) {
                        afficherErreur("Erreur", "Veuillez sélectionner un forfait");
                        return null;
                    }
                    if (numeroTelephoneField.getText().trim().isEmpty()) {
                        afficherErreur("Erreur", "Le numéro de téléphone est requis");
                        return null;
                    }

                    // Vérifier si c'est une nouvelle souscription et que le client a déjà un abonnement
                    if (contrat == null && serviceClient.clientADejaUnAbonnementActif(clientCombo.getValue().getId())) {
                        afficherErreur("Erreur", "Ce client a déjà un abonnement actif.\nIl ne peut pas en avoir un deuxième.");
                        return null;
                    }

                    Contrat nouveauContrat = contrat != null ? contrat : new Contrat();
                    nouveauContrat.setClientId(clientCombo.getValue().getId());
                    nouveauContrat.setTypeAbonnementId(typeAbonnementCombo.getValue().getId());
                    nouveauContrat.setNumeroTelephone(numeroTelephoneField.getText().trim());
                    nouveauContrat.setDateDebut(dateDebutPicker.getValue());
                    nouveauContrat.setDureeEnMois(dureeSpinner.getValue());
                    nouveauContrat.setDateFin(dateDebutPicker.getValue().plusMonths(dureeSpinner.getValue()));
                    nouveauContrat.setStatut(statutCombo.getValue());
                    nouveauContrat.setNotes(notesArea.getText().trim());

                    return nouveauContrat;
                } catch (Exception e) {
                    afficherErreur("Erreur", "Données invalides: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        return dialog;
    }

    // Voir les détails du contrat sélectionné
    public void voirDetails() {
        Contrat selected = tableContrats.getSelectionModel().getSelectedItem();
        if (selected != null) {
            afficherDetailsContrat(selected);
        } else {
            afficherErreur("Erreur", "Veuillez sélectionner un contrat");
        }
    }

    // Afficher les détails d'un contrat
    private void afficherDetailsContrat(Contrat contrat) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails de l'Abonnement");
        alert.setHeaderText("Abonnement #" + contrat.getId());

        String details = String.format(
                "Client: %s\n" +
                        "Téléphone: %s\n" +
                        "Opérateur: %s\n" +
                        "Forfait: %s\n" +
                        "Montant: %.2f DH/mois\n" +
                        "Date début: %s\n" +
                        "Date fin: %s\n" +
                        "Durée: %d mois\n" +
                        "Statut: %s\n",
                contrat.getClientNom(),
                contrat.getNumeroTelephone(),
                contrat.getTypeAbonnement().getOperateur(),
                contrat.getTypeAbonnement().getNom(),
                contrat.getTypeAbonnement().getPrix(),
                contrat.getDateDebut().format(formatDate),
                contrat.getDateFin().format(formatDate),
                contrat.getDureeEnMois(),
                contrat.getStatut().getLibelle()
        );

        if (contrat.getNotes() != null && !contrat.getNotes().isEmpty()) {
            details += "\nNotes:\n" + contrat.getNotes();
        }

        alert.setContentText(details);
        alert.showAndWait();
    }

  

    // Mettre à jour les statistiques
    private void mettreAJourStatistiques() {
        // Statistiques supprimées - plus besoin de cette méthode
        /*
        int total = daoContrat.compterContrats();
        ContratDAO tempDAO = new ContratDAO();
        int actifs = tempDAO.compterContratsParStatut(Contrat.Statut.ACTIF);
        int expires = tempDAO.compterContratsParStatut(Contrat.Statut.EXPIRE);

        totalContratsLabel.setText(String.valueOf(total));
        contratsActifsLabel.setText(String.valueOf(actifs));
        contratsExpiresLabel.setText(String.valueOf(expires));
        */
    }

    // Mettre à jour le message de statut
    private void mettreAJourStatus(String message) {
        statusLabel.setText(message);
    }

    // Afficher un message de succès
    private void afficherSucces(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Afficher un message d'erreur
    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Télécharger le PDF de l'abonnement sélectionné
    @FXML
    public void telechargerPDF() {
        Contrat selected = tableContrats.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (selected.getStatut() == Contrat.Statut.ACTIF) {
                genererPDFAbonnement(selected);
            } else {
                afficherErreur("Erreur", "Seuls les abonnements actifs peuvent être téléchargés en PDF");
            }
        } else {
            afficherErreur("Erreur", "Veuillez sélectionner un abonnement");
        }
    }

    // Générer le PDF de l'abonnement
    private void genererPDFAbonnement(Contrat contrat) {
        try {
            // Choisir le répertoire de sauvegarde
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Choisir le dossier de sauvegarde");
            directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));
            
            File repertoire = directoryChooser.showDialog(btnTelechargerPDF.getScene().getWindow());
            if (repertoire != null) {
                // Créer le nom du fichier
                String nomFichier = String.format("Abonnement_%s_%s_%s.pdf",
                    contrat.getClientNom().replaceAll("[^a-zA-Z0-9]", "_"),
                    contrat.getTypeAbonnement().getOperateur().replaceAll("[^a-zA-Z0-9]", "_"),
                    contrat.getDateDebut().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                
                String cheminComplet = repertoire.getAbsolutePath() + File.separator + nomFichier;
                
                // Générer le PDF pour abonnement
                boolean succes = PDFGenerator.genererAbonnementPDF(
                    contrat.getClientNom(),
                    contrat.getTypeAbonnement().getOperateur(),
                    contrat.getTypeAbonnement().getNom(),
                    contrat.getTypeAbonnement().getPrix(),
                    contrat.getNumeroTelephone(),
                    contrat.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    contrat.getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cheminComplet
                );
                
                if (succes) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("PDF Généré");
                    alert.setHeaderText("Abonnement téléchargé avec succès !");
                    alert.setContentText("Le fichier a été sauvegardé dans :\n" + cheminComplet);
                    alert.showAndWait();
                } else {
                    afficherErreur("Erreur", "Impossible de générer le PDF");
                }
            }
        } catch (Exception e) {
            System.err.println("✗ Erreur génération PDF abonnement: " + e.getMessage());
            e.printStackTrace();
            afficherErreur("Erreur", "Erreur lors de la génération du PDF: " + e.getMessage());
        }
    }
}