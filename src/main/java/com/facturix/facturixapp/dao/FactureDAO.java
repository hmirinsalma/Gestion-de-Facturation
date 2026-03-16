package com.facturix.facturixapp.dao;

import com.facturix.facturixapp.model.Facture;
import com.facturix.facturixapp.model.Facture.StatutFacture;
import com.facturix.facturixapp.model.Facture.TypeServiceFacture;
import com.facturix.facturixapp.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FactureDAO {
    private final Connection connection;

    public FactureDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    public boolean ajouterFacture(Facture facture) {
        String sql = "INSERT INTO factures (client_id, fournisseur_id, numero_compteur, type_service, montant, mois, annee, date_echeance, statut, reference_paiement, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, facture.getClientId());
            stmt.setInt(2, facture.getFournisseurId());
            stmt.setString(3, facture.getNumeroCompteur());
            stmt.setString(4, facture.getTypeService().getLibelle());
            stmt.setDouble(5, facture.getMontant());
            stmt.setString(6, facture.getMois());
            stmt.setInt(7, facture.getAnnee());
            stmt.setDate(8, Date.valueOf(facture.getDateEcheance()));
            stmt.setString(9, facture.getStatut().getLibelle());
            stmt.setString(10, facture.getReferencePaiement());
            stmt.setString(11, facture.getNotes());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    facture.setId(generatedKeys.getInt(1));
                }
                System.out.println("✓ Facture ajoutée (ID: " + facture.getId() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur ajout facture: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean modifierFacture(Facture facture) {
        String sql = "UPDATE factures SET client_id = ?, fournisseur_id = ?, numero_compteur = ?, type_service = ?, montant = ?, mois = ?, annee = ?, date_echeance = ?, statut = ?, reference_paiement = ?, notes = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, facture.getClientId());
            stmt.setInt(2, facture.getFournisseurId());
            stmt.setString(3, facture.getNumeroCompteur());
            stmt.setString(4, facture.getTypeService().getLibelle());
            stmt.setDouble(5, facture.getMontant());
            stmt.setString(6, facture.getMois());
            stmt.setInt(7, facture.getAnnee());
            stmt.setDate(8, Date.valueOf(facture.getDateEcheance()));
            stmt.setString(9, facture.getStatut().getLibelle());
            stmt.setString(10, facture.getReferencePaiement());
            stmt.setString(11, facture.getNotes());
            stmt.setInt(12, facture.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✓ Facture modifiée (ID: " + facture.getId() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur modification facture: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean supprimerFacture(int factureId) {
        String sql = "DELETE FROM factures WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, factureId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✓ Facture supprimée (ID: " + factureId + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur suppression facture: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public Facture getFactureParId(int factureId) {
        String sql = "SELECT f.*, CONCAT(cl.prenom, ' ', cl.nom) as client_nom, fou.nom as fournisseur_nom " +
                "FROM factures f " +
                "JOIN clients cl ON f.client_id = cl.id " +
                "JOIN fournisseurs fou ON f.fournisseur_id = fou.id " +
                "WHERE f.id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, factureId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToFacture(rs);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération facture: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<Facture> getToutesLesFactures() {
        List<Facture> factures = new ArrayList<>();
        String sql = "SELECT f.*, CONCAT(cl.prenom, ' ', cl.nom) as client_nom, fou.nom as fournisseur_nom " +
                "FROM factures f " +
                "JOIN clients cl ON f.client_id = cl.id " +
                "JOIN fournisseurs fou ON f.fournisseur_id = fou.id " +
                "ORDER BY f.annee DESC, f.mois DESC, f.date_creation DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                factures.add(mapResultSetToFacture(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération factures: " + e.getMessage());
            e.printStackTrace();
        }
        return factures;
    }

    public List<Facture> getFacturesParClient(int clientId) {
        List<Facture> factures = new ArrayList<>();
        String sql = "SELECT f.*, CONCAT(cl.prenom, ' ', cl.nom) as client_nom, fou.nom as fournisseur_nom " +
                "FROM factures f " +
                "JOIN clients cl ON f.client_id = cl.id " +
                "JOIN fournisseurs fou ON f.fournisseur_id = fou.id " +
                "WHERE f.client_id = ? " +
                "ORDER BY f.annee DESC, f.mois DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                factures.add(mapResultSetToFacture(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération factures client: " + e.getMessage());
            e.printStackTrace();
        }
        return factures;
    }

    public List<Facture> getFacturesParStatut(StatutFacture statut) {
        List<Facture> factures = new ArrayList<>();
        String sql = "SELECT f.*, CONCAT(cl.prenom, ' ', cl.nom) as client_nom, fou.nom as fournisseur_nom " +
                "FROM factures f " +
                "JOIN clients cl ON f.client_id = cl.id " +
                "JOIN fournisseurs fou ON f.fournisseur_id = fou.id " +
                "WHERE f.statut = ? " +
                "ORDER BY f.date_echeance ASC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, statut.getLibelle());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                factures.add(mapResultSetToFacture(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération factures par statut: " + e.getMessage());
            e.printStackTrace();
        }
        return factures;
    }

    public List<Facture> getFacturesParTypeService(TypeServiceFacture typeService) {
        List<Facture> factures = new ArrayList<>();
        String sql = "SELECT f.*, CONCAT(cl.prenom, ' ', cl.nom) as client_nom, fou.nom as fournisseur_nom " +
                "FROM factures f " +
                "JOIN clients cl ON f.client_id = cl.id " +
                "JOIN fournisseurs fou ON f.fournisseur_id = fou.id " +
                "WHERE f.type_service = ? " +
                "ORDER BY f.date_creation DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, typeService.getLibelle());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                factures.add(mapResultSetToFacture(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération factures par type: " + e.getMessage());
            e.printStackTrace();
        }
        return factures;
    }

    public List<Facture> getFacturesEnRetard() {
        List<Facture> factures = new ArrayList<>();
        String sql = "SELECT f.*, CONCAT(cl.prenom, ' ', cl.nom) as client_nom, fou.nom as fournisseur_nom " +
                "FROM factures f " +
                "JOIN clients cl ON f.client_id = cl.id " +
                "JOIN fournisseurs fou ON f.fournisseur_id = fou.id " +
                "WHERE f.statut IN ('En attente', 'En retard') AND f.date_echeance < CURDATE() " +
                "ORDER BY f.date_echeance ASC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                factures.add(mapResultSetToFacture(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération factures en retard: " + e.getMessage());
            e.printStackTrace();
        }
        return factures;
    }

    public boolean marquerCommePayee(int factureId, LocalDate datePaiement, String referencePaiement) {
        String sql = "UPDATE factures SET statut = 'Payée', date_paiement = ?, reference_paiement = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(datePaiement));
            stmt.setString(2, referencePaiement);
            stmt.setInt(3, factureId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✓ Facture marquée comme payée (ID: " + factureId + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur marquage paiement: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public void mettreAJourFacturesEnRetard() {
        String sql = "UPDATE factures SET statut = 'En retard' WHERE date_echeance < CURDATE() AND statut = 'En attente'";

        try (Statement stmt = connection.createStatement()) {
            int rowsAffected = stmt.executeUpdate(sql);
            if (rowsAffected > 0) {
                System.out.println("✓ " + rowsAffected + " facture(s) en retard mise(s) à jour");
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur mise à jour factures en retard: " + e.getMessage());
        }
    }

    public int compterFactures() {
        String sql = "SELECT COUNT(*) FROM factures";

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

    public int compterFacturesParStatut(StatutFacture statut) {
        String sql = "SELECT COUNT(*) FROM factures WHERE statut = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, statut.getLibelle());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage par statut: " + e.getMessage());
        }
        return 0;
    }

    public double calculerTotalFacturesPayees() {
        String sql = "SELECT SUM(montant) FROM factures WHERE statut = 'Payée'";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur calcul total payé: " + e.getMessage());
        }
        return 0.0;
    }

    public double calculerTotalFacturesEnAttente() {
        String sql = "SELECT SUM(montant) FROM factures WHERE statut IN ('En attente', 'En retard')";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur calcul total en attente: " + e.getMessage());
        }
        return 0.0;
    }

    private Facture mapResultSetToFacture(ResultSet rs) throws SQLException {
        Facture facture = new Facture();
        facture.setId(rs.getInt("id"));
        facture.setClientId(rs.getInt("client_id"));
        facture.setClientNom(rs.getString("client_nom"));
        facture.setFournisseurId(rs.getInt("fournisseur_id"));
        facture.setFournisseurNom(rs.getString("fournisseur_nom"));
        facture.setNumeroCompteur(rs.getString("numero_compteur"));
        facture.setTypeService(TypeServiceFacture.fromString(rs.getString("type_service")));
        facture.setMontant(rs.getDouble("montant"));
        facture.setMois(rs.getString("mois"));
        facture.setAnnee(rs.getInt("annee"));

        Date dateEcheance = rs.getDate("date_echeance");
        if (dateEcheance != null) {
            facture.setDateEcheance(dateEcheance.toLocalDate());
        }

        facture.setStatut(StatutFacture.fromString(rs.getString("statut")));
        facture.setReferencePaiement(rs.getString("reference_paiement"));

        Date datePaiement = rs.getDate("date_paiement");
        if (datePaiement != null) {
            facture.setDatePaiement(datePaiement.toLocalDate());
        }

        facture.setNotes(rs.getString("notes"));

        Timestamp dateCreation = rs.getTimestamp("date_creation");
        if (dateCreation != null) {
            facture.setDateCreation(dateCreation.toLocalDateTime());
        }

        Timestamp dateModification = rs.getTimestamp("date_modification");
        if (dateModification != null) {
            facture.setDateModification(dateModification.toLocalDateTime());
        }

        return facture;
    }
}