package com.facturix.facturixapp.dao;

import com.facturix.facturixapp.util.DatabaseManager;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * DAO pour les statistiques et rapports (version simplifiée)
 */
public class StatistiquesDAO {
    private final Connection connection;

    public StatistiquesDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

   
    public int getTotalClients() {
        String sql = "SELECT COUNT(*) FROM clients";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage clients: " + e.getMessage());
        }
        return 0;
    }

    public int getTotalContratsActifs() {
        String sql = "SELECT COUNT(*) FROM contrats WHERE statut = 'Actif'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage contrats: " + e.getMessage());
        }
        return 0;
    }

    public int getTotalFacturesPayees() {
        String sql = "SELECT COUNT(*) FROM factures WHERE statut = 'Payée'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage factures: " + e.getMessage());
        }
        return 0;
    }

    public double getTotalPaiementsRecus() {
        String sql = "SELECT SUM(montant) FROM paiements WHERE statut = 'Payé'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur total paiements: " + e.getMessage());
        }
        return 0.0;
    }

    public int getTotalFacturesEnAttente() {
        String sql = "SELECT COUNT(*) FROM factures WHERE statut = 'En attente'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage factures en attente: " + e.getMessage());
        }
        return 0;
    }

    public double getTotalFacturesPayees_Montant() {
        String sql = "SELECT SUM(montant) FROM factures WHERE statut = 'Payée'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur total factures: " + e.getMessage());
        }
        return 0.0;
    }

    // =============================================
    // REVENUS AVEC COMMISSIONS - LOGIQUE CORRECTE
    // =============================================

    public double getTotalRevenusCollectes() {
        // TOUS les revenus qui passent par ton point de service
        double totalPaiements = getTotalPaiementsRecus();
        double totalFactures = getTotalFacturesPayees_Montant();
        return totalPaiements + totalFactures;
    }

    public double getMaCommission() {
        // TA commission sur tous les revenus (2% par défaut)
        double commission = 2.0; // Peut être récupéré des paramètres
        double totalRevenus = getTotalRevenusCollectes();
        return totalRevenus * (commission / 100.0);
    }

    public double getRevenusVersEntreprises() {
        // Ce qui va aux fournisseurs (98% des revenus)
        double totalRevenus = getTotalRevenusCollectes();
        double maCommission = getMaCommission();
        return totalRevenus - maCommission;
    }

    // =============================================
    // RÉPARTITION DES REVENUS
    // =============================================

    public Map<String, Double> getRevenusParType() {
        Map<String, Double> revenus = new HashMap<>();

        // Revenus abonnements
        String sql1 = "SELECT SUM(montant) as total FROM paiements WHERE statut = 'Payé'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql1)) {
            if (rs.next()) {
                double total = rs.getDouble("total");
                if (total > 0) {
                    revenus.put("Abonnements Téléphoniques", total);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur revenus abonnements: " + e.getMessage());
        }

        // Revenus eau
        String sql2 = "SELECT SUM(montant) as total FROM factures WHERE statut = 'Payée' AND type_service = 'Eau'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql2)) {
            if (rs.next()) {
                double total = rs.getDouble("total");
                if (total > 0) {
                    revenus.put("Factures Eau", total);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur revenus eau: " + e.getMessage());
        }

        // Revenus électricité
        String sql3 = "SELECT SUM(montant) as total FROM factures WHERE statut = 'Payée' AND type_service = 'Électricité'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql3)) {
            if (rs.next()) {
                double total = rs.getDouble("total");
                if (total > 0) {
                    revenus.put("Factures Électricité", total);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur revenus électricité: " + e.getMessage());
        }

        return revenus;
    }
}
