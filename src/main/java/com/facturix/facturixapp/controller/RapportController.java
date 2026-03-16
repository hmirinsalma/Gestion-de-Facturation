package com.facturix.facturixapp.controller;

import com.facturix.facturixapp.dao.StatistiquesDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * Controller pour les rapports et statistiques
 */
public class RapportController implements Initializable {

    // Labels de statistiques - RÉACTIVÉS
    @FXML private Label totalClientsLabel;
    @FXML private Label totalRevenusLabel;
    @FXML private Label abonnementsActifsLabel;
    @FXML private Label facturesEnAttenteLabel;
    @FXML private Label commissionsGagneesLabel;
    @FXML private Label revenusEntrepriseLabel;
    @FXML private PieChart repartitionChart;

    private StatistiquesDAO statistiquesDao;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        statistiquesDao = new StatistiquesDAO();

        chargerStatistiquesGlobales();
        chargerGraphiqueRepartition();
    }

    private void chargerStatistiquesGlobales() {
        try {
            // Utilisation directe du DAO avec les bonnes méthodes
            int totalClients = statistiquesDao.getTotalClients();
            int contratsActifs = statistiquesDao.getTotalContratsActifs();
            int facturesEnAttente = statistiquesDao.getTotalFacturesEnAttente();
            
            // Calculer SEULEMENT le total des revenus
            double totalRevenusCollectes = statistiquesDao.getTotalRevenusCollectes();

            totalClientsLabel.setText(String.valueOf(totalClients));
            totalRevenusLabel.setText(String.format("%.2f DH", totalRevenusCollectes));
            abonnementsActifsLabel.setText(String.valueOf(contratsActifs));
            facturesEnAttenteLabel.setText(String.valueOf(facturesEnAttente));
            
            // NE PLUS afficher les statistiques de commission
            if (commissionsGagneesLabel != null) {
                commissionsGagneesLabel.setVisible(false);
            }
            if (revenusEntrepriseLabel != null) {
                revenusEntrepriseLabel.setVisible(false);
            }
            
            System.out.println("✓ Statistiques chargées: " + totalClients + " clients");
            System.out.println("✓ Revenus totaux collectés: " + totalRevenusCollectes + " DH");
        } catch (Exception e) {
            System.err.println("✗ Erreur chargement statistiques: " + e.getMessage());
            e.printStackTrace();
            
            // Valeurs par défaut en cas d'erreur
            totalClientsLabel.setText("0");
            totalRevenusLabel.setText("0.00 DH");
            abonnementsActifsLabel.setText("0");
            facturesEnAttenteLabel.setText("0");
        }
    }

    private void chargerGraphiqueRepartition() {
        try {
            repartitionChart.getData().clear();

            StatistiquesDAO tempDAO = new StatistiquesDAO();
            Map<String, Double> revenus = tempDAO.getRevenusParType();

            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

            for (Map.Entry<String, Double> entry : revenus.entrySet()) {
                if (entry.getValue() > 0) {
                    pieData.add(new PieChart.Data(
                            entry.getKey() + "\n" + String.format("%.0f DH", entry.getValue()),
                            entry.getValue()
                    ));
                }
            }

            repartitionChart.setData(pieData);
            repartitionChart.setLegendVisible(true);
            
            System.out.println("✓ Graphique chargé avec " + pieData.size() + " éléments");
        } catch (Exception e) {
            System.err.println("✗ Erreur chargement graphique: " + e.getMessage());
            e.printStackTrace();
        }
    }
}