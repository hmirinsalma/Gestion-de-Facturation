package com.facturix.facturixapp.dao;

import com.facturix.facturixapp.model.TypeAbonnement;
import com.facturix.facturixapp.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des types d'abonnement
 */
public class TypeAbonnementDAO {
    private final Connection connection;

    public TypeAbonnementDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    // =============================================
    // MÉTHODES DE RÉCUPÉRATION
    // =============================================

    public List<TypeAbonnement> getTousLesTypesAbonnement() {
        List<TypeAbonnement> types = new ArrayList<>();
        String sql = "SELECT * FROM types_abonnement WHERE actif = TRUE ORDER BY operateur, prix";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                types.add(mapResultSetToTypeAbonnement(rs));
            }
            System.out.println("✓ " + types.size() + " type(s) d'abonnement récupéré(s)");
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération types abonnement: " + e.getMessage());
        }
        return types;
    }

    public List<TypeAbonnement> getTypesAbonnementParOperateur(String operateur) {
        List<TypeAbonnement> types = new ArrayList<>();
        String sql = "SELECT * FROM types_abonnement WHERE operateur = ? AND actif = TRUE ORDER BY prix_base";  // ← CHANGÉ

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, operateur);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                types.add(mapResultSetToTypeAbonnement(rs));
            }
            System.out.println("✓ " + types.size() + " type(s) pour " + operateur);
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération types par opérateur: " + e.getMessage());
            e.printStackTrace();
        }
        return types;
    }

    public TypeAbonnement getTypeAbonnementParId(int id) {
        String sql = "SELECT * FROM types_abonnement WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToTypeAbonnement(rs);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération type abonnement: " + e.getMessage());
        }
        return null;
    }

    // =============================================
    // MÉTHODES CRUD
    // =============================================

    public boolean ajouterTypeAbonnement(TypeAbonnement type) {
        String sql = "INSERT INTO types_abonnement (nom, operateur, prix, description, actif) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, type.getNom());
            stmt.setString(2, type.getOperateur());
            stmt.setDouble(3, type.getPrix());
            stmt.setString(4, type.getDescription());
            stmt.setBoolean(5, type.getActif() != null ? type.getActif() : true);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    type.setId(generatedKeys.getInt(1));
                }
                System.out.println("✓ Type abonnement ajouté (ID: " + type.getId() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur ajout type abonnement: " + e.getMessage());
        }
        return false;
    }

    public boolean modifierTypeAbonnement(TypeAbonnement type) {
        String sql = "UPDATE types_abonnement SET nom = ?, operateur = ?, prix = ?, description = ?, actif = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, type.getNom());
            stmt.setString(2, type.getOperateur());
            stmt.setDouble(3, type.getPrix());
            stmt.setString(4, type.getDescription());
            stmt.setBoolean(5, type.getActif());
            stmt.setInt(6, type.getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✓ Type abonnement modifié (ID: " + type.getId() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur modification type abonnement: " + e.getMessage());
        }
        return false;
    }

    public boolean supprimerTypeAbonnement(int id) {
        String sql = "DELETE FROM types_abonnement WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✓ Type abonnement supprimé (ID: " + id + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur suppression type abonnement: " + e.getMessage());
        }
        return false;
    }

    // =============================================
    // MÉTHODE MAPPER
    // =============================================

    private TypeAbonnement mapResultSetToTypeAbonnement(ResultSet rs) throws SQLException {
        TypeAbonnement type = new TypeAbonnement();
        type.setId(rs.getInt("id"));
        type.setNom(rs.getString("nom"));
        type.setOperateur(rs.getString("operateur"));
        type.setPrix(rs.getDouble("prix_base"));  // ← CHANGÉ prix en prix_base
        type.setDescription(rs.getString("description"));
        type.setActif(rs.getBoolean("actif"));

        try {
            type.setDateCreation(rs.getDate("date_creation").toLocalDate());
        } catch (SQLException e) {
            // Colonne non disponible
        }

        return type;
    }
}