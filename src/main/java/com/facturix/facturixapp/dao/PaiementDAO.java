package com.facturix.facturixapp.dao;

import com.facturix.facturixapp.model.Paiement;
import com.facturix.facturixapp.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des paiements
 */
public class PaiementDAO {
    private final Connection connection;

    public PaiementDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    // =============================================
    // MÉTHODES CRUD
    // =============================================

    public boolean ajouterPaiement(Paiement paiement) {
        String sql = "INSERT INTO paiements (contrat_id, montant, date_paiement, reference, statut) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, paiement.getContratId());
            stmt.setDouble(2, paiement.getMontant());
            stmt.setDate(3, Date.valueOf(paiement.getDatePaiement()));
            stmt.setString(4, paiement.getReference());
            stmt.setString(5, paiement.getStatut().getLibelle());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    paiement.setId(generatedKeys.getInt(1));
                }
                System.out.println("✓ Paiement ajouté (ID: " + paiement.getId() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur ajout paiement: " + e.getMessage());
        }
        return false;
    }

    public boolean modifierPaiement(Paiement paiement) {
        String sql = "UPDATE paiements SET contrat_id = ?, montant = ?, date_paiement = ?, reference = ?, statut = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, paiement.getContratId());
            stmt.setDouble(2, paiement.getMontant());
            stmt.setDate(3, Date.valueOf(paiement.getDatePaiement()));
            stmt.setString(4, paiement.getReference());
            stmt.setString(5, paiement.getStatut().getLibelle());
            stmt.setInt(6, paiement.getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✓ Paiement modifié (ID: " + paiement.getId() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur modification paiement: " + e.getMessage());
        }
        return false;
    }

    public boolean supprimerPaiement(int id) {
        String sql = "DELETE FROM paiements WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✓ Paiement supprimé (ID: " + id + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur suppression paiement: " + e.getMessage());
        }
        return false;
    }

    // =============================================
    // MÉTHODES DE RÉCUPÉRATION
    // =============================================

    public Paiement getPaiementParId(int id) {
        String sql = "SELECT * FROM paiements WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToPaiement(rs);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération paiement: " + e.getMessage());
        }
        return null;
    }

    public List<Paiement> getTousLesPaiements() {
        List<Paiement> paiements = new ArrayList<>();
        String sql = "SELECT * FROM paiements ORDER BY date_paiement DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                paiements.add(mapResultSetToPaiement(rs));
            }
            System.out.println("✓ " + paiements.size() + " paiement(s) récupéré(s)");
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération paiements: " + e.getMessage());
        }
        return paiements;
    }

    public List<Paiement> getPaiementsParContrat(int contratId) {
        List<Paiement> paiements = new ArrayList<>();
        String sql = "SELECT * FROM paiements WHERE contrat_id = ? ORDER BY date_paiement DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, contratId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                paiements.add(mapResultSetToPaiement(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération paiements par contrat: " + e.getMessage());
        }
        return paiements;
    }

    public List<Paiement> getPaiementsParStatut(Paiement.Statut statut) {
        List<Paiement> paiements = new ArrayList<>();
        String sql = "SELECT * FROM paiements WHERE statut = ? ORDER BY date_paiement DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, statut.getLibelle());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                paiements.add(mapResultSetToPaiement(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération paiements par statut: " + e.getMessage());
        }
        return paiements;
    }

    public List<Paiement> getPaiementsParPeriode(LocalDate dateDebut, LocalDate dateFin) {
        List<Paiement> paiements = new ArrayList<>();
        String sql = "SELECT * FROM paiements WHERE date_paiement BETWEEN ? AND ? ORDER BY date_paiement DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(dateDebut));
            stmt.setDate(2, Date.valueOf(dateFin));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                paiements.add(mapResultSetToPaiement(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération paiements par période: " + e.getMessage());
        }
        return paiements;
    }

    // =============================================
    // MÉTHODES STATISTIQUES
    // =============================================

    public double getTotalPaiementsParContrat(int contratId) {
        String sql = "SELECT SUM(montant) FROM paiements WHERE contrat_id = ? AND statut = 'Payé'";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, contratId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur calcul total paiements: " + e.getMessage());
        }
        return 0.0;
    }

    public int compterPaiements() {
        String sql = "SELECT COUNT(*) FROM paiements";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage paiements: " + e.getMessage());
        }
        return 0;
    }

    public int compterPaiementsParStatut(Paiement.Statut statut) {
        String sql = "SELECT COUNT(*) FROM paiements WHERE statut = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, statut.getLibelle());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage paiements par statut: " + e.getMessage());
        }
        return 0;
    }

    // =============================================
    // MÉTHODE MAPPER
    // =============================================

    private Paiement mapResultSetToPaiement(ResultSet rs) throws SQLException {
        Paiement paiement = new Paiement();
        paiement.setId(rs.getInt("id"));
        paiement.setContratId(rs.getInt("contrat_id"));
        paiement.setMontant(rs.getDouble("montant"));
        paiement.setDatePaiement(rs.getDate("date_paiement").toLocalDate());
        paiement.setReference(rs.getString("reference"));
        paiement.setStatut(Paiement.Statut.fromString(rs.getString("statut")));

        try {
            paiement.setDateCreation(rs.getDate("date_creation").toLocalDate());
        } catch (SQLException e) {
            // Colonne non disponible
        }

        return paiement;
    }
}