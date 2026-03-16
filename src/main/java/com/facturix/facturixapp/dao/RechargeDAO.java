package com.facturix.facturixapp.dao;

import com.facturix.facturixapp.model.Recharge;
import com.facturix.facturixapp.model.TypeRecharge;
import com.facturix.facturixapp.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RechargeDAO {
    private final Connection connection;

    public RechargeDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    public boolean ajouterRecharge(Recharge recharge) {
        String sql = "INSERT INTO recharges (client_id, type_recharge_id, numero_carte, numero_telephone, " +
                "montant, date_recharge, reference, statut, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // DEBUG : Afficher les valeurs
            System.out.println("=== AJOUT RECHARGE ===");
            System.out.println("Client ID: " + recharge.getClientId());
            System.out.println("Type Recharge ID: " + recharge.getTypeRechargeId());
            System.out.println("Numéro Carte: " + recharge.getNumeroCarte());
            System.out.println("Numéro Téléphone: " + recharge.getNumeroTelephone());
            System.out.println("Montant: " + recharge.getMontant());
            System.out.println("Date: " + recharge.getDateRecharge());
            System.out.println("Référence: " + recharge.getReference());
            System.out.println("Statut: " + recharge.getStatut().name());
            System.out.println("Notes: " + recharge.getNotes());

            stmt.setInt(1, recharge.getClientId());
            stmt.setInt(2, recharge.getTypeRechargeId());

            // Gérer NULL pour numero_carte
            if (recharge.getNumeroCarte() != null && !recharge.getNumeroCarte().isEmpty()) {
                stmt.setString(3, recharge.getNumeroCarte());
            } else {
                stmt.setNull(3, java.sql.Types.VARCHAR);
            }

            // Gérer NULL pour numero_telephone
            if (recharge.getNumeroTelephone() != null && !recharge.getNumeroTelephone().isEmpty()) {
                stmt.setString(4, recharge.getNumeroTelephone());
            } else {
                stmt.setNull(4, java.sql.Types.VARCHAR);
            }

            stmt.setDouble(5, recharge.getMontant());
            stmt.setDate(6, Date.valueOf(recharge.getDateRecharge()));
            stmt.setString(7, recharge.getReference());

            // CORRECTION : Utiliser name() au lieu de getLibelle()
            stmt.setString(8, recharge.getStatut().name());

            // Gérer NULL pour notes
            if (recharge.getNotes() != null && !recharge.getNotes().isEmpty()) {
                stmt.setString(9, recharge.getNotes());
            } else {
                stmt.setNull(9, java.sql.Types.VARCHAR);
            }

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    recharge.setId(generatedKeys.getInt(1));
                }
                System.out.println("✓ Recharge ajoutée (ID: " + recharge.getId() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ ERREUR SQL lors de l'ajout de la recharge:");
            System.err.println("Message: " + e.getMessage());
            System.err.println("Code erreur: " + e.getErrorCode());
            System.err.println("SQL State: " + e.getSQLState());
            e.printStackTrace();
        }
        return false;
    }
    public boolean supprimerRecharge(Integer id) {
        String sql = "DELETE FROM recharges WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✓ Recharge supprimée (ID: " + id + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur suppression recharge: " + e.getMessage());
        }
        return false;
    }

    public List<Recharge> getToutesLesRecharges() {
        List<Recharge> recharges = new ArrayList<>();
        String sql = "SELECT r.*, CONCAT(cl.nom, ' ', cl.prenom) as client_nom, " +
                "tr.categorie, tr.type_carte, tr.operateur, tr.montant as montant_type " +
                "FROM recharges r " +
                "LEFT JOIN clients cl ON r.client_id = cl.id " +
                "LEFT JOIN types_recharge tr ON r.type_recharge_id = tr.id " +
                "ORDER BY r.date_recharge DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                recharges.add(mapResultSetToRecharge(rs));
            }
            System.out.println("✓ " + recharges.size() + " recharge(s) récupérée(s)");
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération recharges: " + e.getMessage());
        }
        return recharges;
    }

    public List<Recharge> getRechargesParCategorie(String categorie) {
        List<Recharge> recharges = new ArrayList<>();
        String sql = "SELECT r.*, CONCAT(cl.nom, ' ', cl.prenom) as client_nom, " +
                "tr.categorie, tr.type_carte, tr.operateur, tr.montant as montant_type " +
                "FROM recharges r " +
                "LEFT JOIN clients cl ON r.client_id = cl.id " +
                "LEFT JOIN types_recharge tr ON r.type_recharge_id = tr.id " +
                "WHERE tr.categorie = ? " +
                "ORDER BY r.date_recharge DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, categorie);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                recharges.add(mapResultSetToRecharge(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération recharges par catégorie: " + e.getMessage());
        }
        return recharges;
    }

    public int compterRecharges() {
        String sql = "SELECT COUNT(*) FROM recharges";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage recharges: " + e.getMessage());
        }
        return 0;
    }

    public int compterRechargesParCategorie(String categorie) {
        String sql = "SELECT COUNT(*) FROM recharges r " +
                "JOIN types_recharge tr ON r.type_recharge_id = tr.id " +
                "WHERE tr.categorie = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, categorie);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage recharges: " + e.getMessage());
        }
        return 0;
    }

    public double getTotalRevenusRecharges() {
        String sql = "SELECT SUM(montant) FROM recharges WHERE statut = 'Effectuée'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur calcul revenus: " + e.getMessage());
        }
        return 0.0;
    }

    public Map<String, Double> getRevenusParCategorie() {
        Map<String, Double> revenus = new HashMap<>();
        String sql = "SELECT tr.categorie, SUM(r.montant) as total " +
                "FROM recharges r " +
                "JOIN types_recharge tr ON r.type_recharge_id = tr.id " +
                "WHERE r.statut = 'Effectuée' " +
                "GROUP BY tr.categorie";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                revenus.put(rs.getString("categorie"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur calcul revenus par catégorie: " + e.getMessage());
        }
        return revenus;
    }

    private Recharge mapResultSetToRecharge(ResultSet rs) throws SQLException {
        Recharge recharge = new Recharge();
        recharge.setId(rs.getInt("id"));
        recharge.setClientId(rs.getInt("client_id"));
        recharge.setTypeRechargeId(rs.getInt("type_recharge_id"));
        recharge.setNumeroCarte(rs.getString("numero_carte"));
        recharge.setNumeroTelephone(rs.getString("numero_telephone"));
        recharge.setMontant(rs.getDouble("montant"));
        recharge.setDateRecharge(rs.getDate("date_recharge").toLocalDate());
        recharge.setReference(rs.getString("reference"));
        recharge.setStatut(Recharge.Statut.fromString(rs.getString("statut")));
        recharge.setNotes(rs.getString("notes"));

        try {
            recharge.setClientNom(rs.getString("client_nom"));
        } catch (SQLException e) {
            // Colonne non disponible
        }

        try {
            TypeRecharge typeRecharge = new TypeRecharge();
            typeRecharge.setId(rs.getInt("type_recharge_id"));
            typeRecharge.setCategorie(rs.getString("categorie"));
            typeRecharge.setTypeCarte(rs.getString("type_carte"));
            typeRecharge.setOperateur(rs.getString("operateur"));
            typeRecharge.setMontant(rs.getDouble("montant_type"));
            recharge.setTypeRecharge(typeRecharge);
        } catch (SQLException e) {
            // Colonnes non disponibles
        }

        return recharge;
    }
}