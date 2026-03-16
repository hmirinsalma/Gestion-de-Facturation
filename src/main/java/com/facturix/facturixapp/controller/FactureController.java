package com.facturix.facturixapp.controller;

import com.facturix.facturixapp.service.FactureService;
import com.facturix.facturixapp.service.ClientService;
import com.facturix.facturixapp.dao.FournisseurDAO;
import com.facturix.facturixapp.model.Client;
import com.facturix.facturixapp.model.Facture;
import com.facturix.facturixapp.model.Facture.StatutFacture;
import com.facturix.facturixapp.model.Facture.TypeServiceFacture;
import com.facturix.facturixapp.model.Fournisseur;
import com.facturix.facturixapp.util.PDFGenerator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Contrôleur pour gérer les factures des clients
 * Permet d'ajouter, modifier, supprimer et payer les factures
 */
public class FactureController implements Initializable {

    // Champs de saisie et boutons de l'interface
    @FXML private TextField rechercheField;
    @FXML private ComboBox<String> filtreStatutCombo;
    @FXML private Button btnAjouter;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;
    @FXML private Button btnVoirDetails;
    @FXML private Button btnPayer;
    @FXML private Button btnTelechargerPDF;
    @FXML private TableView<Facture> tableFactures;
    // Labels de statistiques supprimés
    // @FXML private Label totalFacturesLabel;
    // @FXML private Label facturesPayeesLabel;
    // @FXML private Label facturesEnAttenteLabel;
    
    // Colonnes du tableau des factures
    @FXML private TableColumn<Facture, String> colClient;
    @FXML private TableColumn<Facture, String> colFournisseur;
    @FXML private TableColumn<Facture, String> colCompteur;
    @FXML private TableColumn<Facture, String> colType;
    @FXML private TableColumn<Facture, String> colMontant;
    @FXML private TableColumn<Facture, String> colPeriode;
    @FXML private TableColumn<Facture, String> colEcheance;
    @FXML private TableColumn<Facture, String> colStatut;

    // Services pour accéder aux données
    private FactureService serviceFacture;
    private ClientService serviceClient;
    private FournisseurDAO daoFournisseur;
    private ObservableList<Facture> listeFactures;
    private FilteredList<Facture> facturesFiltrees;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Créer les services
        serviceFacture = new FactureService();
        serviceClient = new ClientService();
        daoFournisseur = new FournisseurDAO();
        listeFactures = FXCollections.observableArrayList();

        preparerTableau();
        preparerFiltres();
        chargerFactures();
        preparerBoutons();
        mettreAJourStats();
        
        // FORCER LE STYLE DES CELLULES APRÈS INITIALISATION
        forcerStyleTableau();
    }
    
    private void forcerStyleTableau() {
        // SOLUTION ULTRA-AGRESSIVE POUR FORCER LA VISIBILITÉ DU TEXTE
        javafx.application.Platform.runLater(() -> {
            // 1. Forcer le style sur les lignes
            tableFactures.setRowFactory(tv -> {
                TableRow<Facture> row = new TableRow<Facture>() {
                    @Override
                    protected void updateItem(Facture item, boolean empty) {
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
            tableFactures.refresh();
            
            // 3. Appliquer le style après un délai supplémentaire
            javafx.application.Platform.runLater(() -> {
                tableFactures.refresh();
            });
        });
    }

    // Préparer les colonnes du tableau
    private void preparerTableau() {
        // Afficher le nom du client
        colClient.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getClientNom()));
        
        // FORCER LA COULEUR DU TEXTE POUR TOUTES LES COLONNES - VERSION ULTRA-AGRESSIVE
        colClient.setCellFactory(column -> new TableCell<Facture, String>() {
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
        
        // Afficher le nom du fournisseur
        colFournisseur.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getFournisseurNom()));
        
        colFournisseur.setCellFactory(column -> new TableCell<Facture, String>() {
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
        
        // Afficher le numéro de compteur
        colCompteur.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getNumeroCompteur()));
        
        colCompteur.setCellFactory(column -> new TableCell<Facture, String>() {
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
        
        // Afficher le type de service
        colType.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getTypeService().getLibelle()));
        
        colType.setCellFactory(column -> new TableCell<Facture, String>() {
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
        
        // Afficher le montant avec "DH"
        colMontant.setCellValueFactory(cellData -> 
            new SimpleStringProperty(String.format("%.2f DH", cellData.getValue().getMontant())));
        
        colMontant.setCellFactory(column -> new TableCell<Facture, String>() {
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
        
        // Afficher la période (mois/année)
        colPeriode.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getMois() + "/" + cellData.getValue().getAnnee()));
        
        colPeriode.setCellFactory(column -> new TableCell<Facture, String>() {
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
        
        // Afficher la date d'échéance
        colEcheance.setCellValueFactory(cellData -> {
            LocalDate echeance = cellData.getValue().getDateEcheance();
            return new SimpleStringProperty(echeance != null ? 
                echeance.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
        });
        
        colEcheance.setCellFactory(column -> new TableCell<Facture, String>() {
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
        
        // Afficher le statut avec des couleurs
        colStatut.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getStatut().getLibelle()));
        
        colStatut.setCellFactory(column -> new TableCell<Facture, String>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(statut);
                    badge.setStyle("-fx-background-radius: 10; -fx-padding: 3 8; -fx-font-size: 11px;");
                    
                    // Choisir la couleur selon le statut
                    switch (statut) {
                        case "Payée":
                            badge.setStyle(badge.getStyle() + "-fx-background-color: #d4edda; -fx-text-fill: #155724;");
                            break;
                        case "En attente":
                            badge.setStyle(badge.getStyle() + "-fx-background-color: #fff3cd; -fx-text-fill: #856404;");
                            break;
                        case "En retard":
                            badge.setStyle(badge.getStyle() + "-fx-background-color: #f8d7da; -fx-text-fill: #721c24;");
                            break;
                        default:
                            badge.setStyle(badge.getStyle() + "-fx-background-color: #e2e3e5; -fx-text-fill: #383d41;");
                    }
                    
                    setGraphic(badge);
                }
            }
        });

        tableFactures.setItems(listeFactures);
    }

    // Préparer les filtres de recherche
    private void preparerFiltres() {
        // Options du filtre par statut
        filtreStatutCombo.getItems().addAll("Toutes", "En attente", "Payée", "En retard", "Annulée");
        filtreStatutCombo.setValue("Toutes");

        // Créer la liste filtrée
        facturesFiltrees = new FilteredList<>(listeFactures, p -> true);
        tableFactures.setItems(facturesFiltrees);

        // Écouter les changements dans la barre de recherche
        rechercheField.textProperty().addListener((observable, oldValue, newValue) -> {
            appliquerFiltres();
        });

        // Écouter les changements dans le filtre statut
        filtreStatutCombo.setOnAction(e -> appliquerFiltres());
    }

    // Appliquer les filtres de recherche
    private void appliquerFiltres() {
        facturesFiltrees.setPredicate(facture -> {
            // Filtrer par texte de recherche avec gestion des valeurs nulles
            String recherche = rechercheField.getText();
            if (recherche != null && !recherche.isEmpty()) {
                String rechercheMin = recherche.toLowerCase();
                
                String clientNom = (facture.getClientNom() != null) ? facture.getClientNom().toLowerCase() : "";
                String fournisseurNom = (facture.getFournisseurNom() != null) ? facture.getFournisseurNom().toLowerCase() : "";
                String numeroCompteur = (facture.getNumeroCompteur() != null) ? facture.getNumeroCompteur().toLowerCase() : "";
                
                if (!clientNom.contains(rechercheMin) &&
                    !fournisseurNom.contains(rechercheMin) &&
                    !numeroCompteur.contains(rechercheMin)) {
                    return false;
                }
            }

            // Filtrer par statut
            String statut = filtreStatutCombo.getValue();
            if (!"Toutes".equals(statut)) {
                if (facture.getStatut() == null || !facture.getStatut().getLibelle().equals(statut)) {
                    return false;
                }
            }

            return true;
        });
    }

    // Préparer les boutons d'action
    private void preparerBoutons() {
        // Désactiver les boutons au début
        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
        btnVoirDetails.setDisable(true);
        btnPayer.setDisable(true);
        btnTelechargerPDF.setDisable(true);
        
        // Activer/désactiver selon ce qui est sélectionné
        tableFactures.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean quelqueChoseSelectionne = newSelection != null;
            boolean estPayee = newSelection != null && newSelection.getStatut() == StatutFacture.PAYEE;
            
            btnModifier.setDisable(!quelqueChoseSelectionne);
            btnSupprimer.setDisable(!quelqueChoseSelectionne);
            btnVoirDetails.setDisable(!quelqueChoseSelectionne);
            btnPayer.setDisable(!quelqueChoseSelectionne || estPayee);
            btnTelechargerPDF.setDisable(!quelqueChoseSelectionne || !estPayee); // PDF seulement pour factures payées
        });
    }

    // Charger toutes les factures depuis la base
    private void chargerFactures() {
        List<Facture> factures = serviceFacture.getToutesLesFactures();
        
        // Supprimer TOUS les doublons avec gestion des valeurs nulles
        List<Facture> facturesSansDoublons = new ArrayList<>();
        Set<String> facturesVues = new HashSet<>();
        
        for (Facture facture : factures) {
            // Créer une clé unique avec gestion des valeurs nulles
            String clientNom = (facture.getClientNom() != null) ? facture.getClientNom().trim() : "null";
            String fournisseurNom = (facture.getFournisseurNom() != null) ? facture.getFournisseurNom().trim() : "null";
            String numeroCompteur = (facture.getNumeroCompteur() != null) ? facture.getNumeroCompteur().trim() : "null";
            String periode = facture.getMois() + "/" + facture.getAnnee();
            
            String cleUnique = clientNom + "_" + 
                              fournisseurNom + "_" + 
                              facture.getMontant() + "_" + 
                              periode + "_" +
                              numeroCompteur;
            
            if (!facturesVues.contains(cleUnique)) {
                facturesVues.add(cleUnique);
                facturesSansDoublons.add(facture);
            }
        }
        
        listeFactures.setAll(facturesSansDoublons);
    }

    // Mettre à jour les statistiques affichées
    private void mettreAJourStats() {
        // Statistiques supprimées - plus besoin de cette méthode
        /*
        int total = serviceFacture.compterFactures();
        int payees = serviceFacture.getFacturesParStatut(StatutFacture.PAYEE).size();
        int enAttente = serviceFacture.getFacturesParStatut(StatutFacture.EN_ATTENTE).size();

        totalFacturesLabel.setText(String.valueOf(total));
        facturesPayeesLabel.setText(String.valueOf(payees));
        facturesEnAttenteLabel.setText(String.valueOf(enAttente));
        */
    }

    // Modifier la facture sélectionnée
    public void modifierFacture() {
        Facture selected = tableFactures.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Dialog<Facture> dialog = creerDialogFacture(selected);
            Optional<Facture> resultat = dialog.showAndWait();

            resultat.ifPresent(factureModifiee -> {
                if (serviceFacture.modifierFacture(factureModifiee)) {
                    chargerFactures();
                    mettreAJourStats();
                    montrerSucces("Facture modifiée avec succès !");
                } else {
                    montrerErreur("Erreur", "Impossible de modifier la facture");
                }
            });
        } else {
            montrerErreur("Erreur", "Veuillez sélectionner une facture");
        }
    }

    // Supprimer la facture sélectionnée
    public void supprimerFacture() {
        Facture selected = tableFactures.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Confirmation");
            confirmation.setHeaderText("Supprimer la facture");
            confirmation.setContentText("Êtes-vous sûr de vouloir supprimer cette facture ?\n\n" +
                "Client: " + selected.getClientNom() + "\n" +
                "Montant: " + String.format("%.2f DH", selected.getMontant()) + "\n" +
                "Période: " + selected.getMois() + "/" + selected.getAnnee());

            Optional<ButtonType> resultat = confirmation.showAndWait();
            if (resultat.isPresent() && resultat.get() == ButtonType.OK) {
                if (serviceFacture.supprimerFacture(selected.getId())) {
                    chargerFactures();
                    mettreAJourStats();
                    montrerSucces("Facture supprimée avec succès !");
                } else {
                    montrerErreur("Erreur", "Impossible de supprimer la facture");
                }
            }
        } else {
            montrerErreur("Erreur", "Veuillez sélectionner une facture");
        }
    }

    // Voir les détails de la facture sélectionnée
    public void voirDetails() {
        Facture selected = tableFactures.getSelectionModel().getSelectedItem();
        if (selected != null) {
            voirFacture(selected);
        } else {
            montrerErreur("Erreur", "Veuillez sélectionner une facture");
        }
    }

    // Payer la facture sélectionnée
    public void payerFacture() {
        Facture selected = tableFactures.getSelectionModel().getSelectedItem();
        if (selected != null) {
            payerFacture(selected);
        } else {
            montrerErreur("Erreur", "Veuillez sélectionner une facture");
        }
    }

    // Télécharger le PDF de la facture sélectionnée
    @FXML
    public void telechargerPDF() {
        Facture selected = tableFactures.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (selected.getStatut() == StatutFacture.PAYEE) {
                genererPDFFacture(selected);
            } else {
                montrerErreur("Erreur", "Seules les factures payées peuvent être téléchargées en PDF");
            }
        } else {
            montrerErreur("Erreur", "Veuillez sélectionner une facture");
        }
    }

    // Ajouter une nouvelle facture
    public void ajouterFacture() {
        Dialog<Facture> dialog = creerDialogFacture(null);
        Optional<Facture> resultat = dialog.showAndWait();

        resultat.ifPresent(facture -> {
            if (serviceFacture.ajouterFacture(facture)) {
                chargerFactures();
                mettreAJourStats();
                montrerSucces("Facture ajoutée avec succès !");
            } else {
                montrerErreur("Erreur", "Impossible d'ajouter la facture");
            }
        });
    }

    // Traiter le paiement d'une facture
    private void payerFacture(Facture facture) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Payer la facture");
        confirmation.setContentText("Confirmer le paiement de " + facture.getMontant() + " DH ?");

        Optional<ButtonType> resultat = confirmation.showAndWait();
        if (resultat.isPresent() && resultat.get() == ButtonType.OK) {
            if (serviceFacture.payerFacture(facture.getId())) {
                chargerFactures();
                mettreAJourStats();
                montrerSucces("Facture payée avec succès !");
            } else {
                montrerErreur("Erreur", "Impossible de payer la facture");
            }
        }
    }

    // Afficher les détails d'une facture
    private void voirFacture(Facture facture) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails de la Facture");
        alert.setHeaderText("Facture N° " + facture.getId());
        
        String details = String.format(
            "Client: %s\nFournisseur: %s\nCompteur: %s\nType: %s\nMontant: %.2f DH\nPériode: %s\nStatut: %s",
            facture.getClientNom(),
            facture.getFournisseurNom(),
            facture.getNumeroCompteur(),
            facture.getTypeService().getLibelle(),
            facture.getMontant(),
            facture.getMois() + "/" + facture.getAnnee(),
            facture.getStatut().getLibelle()
        );
        
        alert.setContentText(details);
        alert.showAndWait();
    }

    // Créer la fenêtre pour ajouter/modifier une facture
    private Dialog<Facture> creerDialogFacture(Facture facture) {
        Dialog<Facture> dialog = new Dialog<>();
        dialog.setTitle(facture == null ? "Nouvelle Facture" : "Modifier Facture");

        ButtonType btnOk = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);
        grille.setPadding(new Insets(20));

        // Champs du formulaire
        ComboBox<Client> clientCombo = new ComboBox<>();
        clientCombo.getItems().addAll(serviceClient.getTousLesClients());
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

        ComboBox<Fournisseur> fournisseurCombo = new ComboBox<>();
        fournisseurCombo.getItems().addAll(daoFournisseur.getTousLesFournisseursActifs());
        fournisseurCombo.setConverter(new javafx.util.StringConverter<Fournisseur>() {
            @Override
            public String toString(Fournisseur fournisseur) {
                return fournisseur != null ? fournisseur.getNom() : "";
            }
            @Override
            public Fournisseur fromString(String string) {
                return null;
            }
        });

        TextField compteurField = new TextField();
        ComboBox<TypeServiceFacture> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(TypeServiceFacture.values());
        TextField montantField = new TextField();
        TextField moisField = new TextField();
        TextField anneeField = new TextField();
        DatePicker echeancePicker = new DatePicker();
        ComboBox<StatutFacture> statutCombo = new ComboBox<>();
        statutCombo.getItems().addAll(StatutFacture.values());

        // Remplir les champs si on modifie une facture existante
        if (facture != null) {
            // Sélectionner le client
            Client clientActuel = clientCombo.getItems().stream()
                .filter(c -> c.getId().equals(facture.getClientId()))
                .findFirst().orElse(null);
            clientCombo.setValue(clientActuel);
            
            // Sélectionner le fournisseur
            Fournisseur fournisseurActuel = fournisseurCombo.getItems().stream()
                .filter(f -> f.getId().equals(facture.getFournisseurId()))
                .findFirst().orElse(null);
            fournisseurCombo.setValue(fournisseurActuel);
            
            compteurField.setText(facture.getNumeroCompteur());
            typeCombo.setValue(facture.getTypeService());
            montantField.setText(String.valueOf(facture.getMontant()));
            moisField.setText(facture.getMois());
            anneeField.setText(String.valueOf(facture.getAnnee()));
            echeancePicker.setValue(facture.getDateEcheance());
            statutCombo.setValue(facture.getStatut());
        } else {
            statutCombo.setValue(StatutFacture.EN_ATTENTE);
        }

        grille.add(new Label("Client:"), 0, 0);
        grille.add(clientCombo, 1, 0);
        grille.add(new Label("Fournisseur:"), 0, 1);
        grille.add(fournisseurCombo, 1, 1);
        grille.add(new Label("N° Compteur:"), 0, 2);
        grille.add(compteurField, 1, 2);
        grille.add(new Label("Type de service:"), 0, 3);
        grille.add(typeCombo, 1, 3);
        grille.add(new Label("Montant:"), 0, 4);
        grille.add(montantField, 1, 4);
        grille.add(new Label("Mois:"), 0, 5);
        grille.add(moisField, 1, 5);
        grille.add(new Label("Année:"), 0, 6);
        grille.add(anneeField, 1, 6);
        grille.add(new Label("Échéance:"), 0, 7);
        grille.add(echeancePicker, 1, 7);
        grille.add(new Label("Statut:"), 0, 8);
        grille.add(statutCombo, 1, 8);

        dialog.getDialogPane().setContent(grille);

        dialog.setResultConverter(bouton -> {
            if (bouton == btnOk) {
                // Vérifier que tous les champs sont remplis
                if (clientCombo.getValue() == null || fournisseurCombo.getValue() == null ||
                    compteurField.getText().trim().isEmpty() || typeCombo.getValue() == null ||
                    montantField.getText().trim().isEmpty() || moisField.getText().trim().isEmpty() ||
                    anneeField.getText().trim().isEmpty()) {
                    montrerErreur("Erreur", "Veuillez remplir tous les champs obligatoires");
                    return null;
                }

                double montant;
                int annee;
                try {
                    montant = Double.parseDouble(montantField.getText());
                    if (montant <= 0) {
                        montrerErreur("Erreur", "Le montant doit être positif");
                        return null;
                    }
                    annee = Integer.parseInt(anneeField.getText());
                } catch (NumberFormatException e) {
                    montrerErreur("Erreur", "Montant ou année invalide");
                    return null;
                }

                Facture factureResultat = facture != null ? facture : new Facture();
                factureResultat.setClientId(clientCombo.getValue().getId());
                factureResultat.setFournisseurId(fournisseurCombo.getValue().getId());
                factureResultat.setNumeroCompteur(compteurField.getText().trim());
                factureResultat.setTypeService(typeCombo.getValue());
                factureResultat.setMontant(montant);
                factureResultat.setMois(moisField.getText().trim());
                factureResultat.setAnnee(annee);
                factureResultat.setDateEcheance(echeancePicker.getValue());
                factureResultat.setStatut(statutCombo.getValue());

                return factureResultat;
            }
            return null;
        });

        return dialog;
    }

    // Afficher un message de succès
    private void montrerSucces(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Afficher un message d'erreur
    private void montrerErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Générer le PDF de la facture
    private void genererPDFFacture(Facture facture) {
        try {
            // Choisir le répertoire de sauvegarde
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Choisir le dossier de sauvegarde");
            directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));
            
            File repertoire = directoryChooser.showDialog(btnTelechargerPDF.getScene().getWindow());
            if (repertoire != null) {
                // Créer le nom du fichier
                String nomFichier = String.format("Facture_%s_%s_%s_%s.pdf",
                    facture.getClientNom().replaceAll("[^a-zA-Z0-9]", "_"),
                    facture.getTypeService().getLibelle().replaceAll("[^a-zA-Z0-9]", "_"),
                    facture.getMois(),
                    facture.getAnnee());
                
                String cheminComplet = repertoire.getAbsolutePath() + File.separator + nomFichier;
                
                // Générer le PDF
                boolean succes = PDFGenerator.genererFacturePDF(
                    facture.getClientNom(),
                    facture.getTypeService().getLibelle(),
                    facture.getMontant(),
                    facture.getMois() + "/" + facture.getAnnee(),
                    facture.getNumeroCompteur(),
                    cheminComplet
                );
                
                if (succes) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("PDF Généré");
                    alert.setHeaderText("Facture téléchargée avec succès !");
                    alert.setContentText("Le fichier a été sauvegardé dans :\n" + cheminComplet);
                    alert.showAndWait();
                } else {
                    montrerErreur("Erreur", "Impossible de générer le PDF");
                }
            }
        } catch (Exception e) {
            System.err.println("✗ Erreur génération PDF: " + e.getMessage());
            e.printStackTrace();
            montrerErreur("Erreur", "Erreur lors de la génération du PDF: " + e.getMessage());
        }
    }
}