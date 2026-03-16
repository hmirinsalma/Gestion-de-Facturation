package com.facturix.facturixapp.dao;

import com.facturix.facturixapp.model.Fournisseur;
import com.facturix.facturixapp.model.Fournisseur.TypeService;
import com.facturix.facturixapp.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAO {
    private final Connection connection;

    public FournisseurDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    public List<Fournisseur> getTousLesFournisseursActifs() {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs WHERE actif = TRUE ORDER BY nom";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                fournisseurs.add(mapResultSetToFournisseur(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération fournisseurs: " + e.getMessage());
            e.printStackTrace();
        }
        return fournisseurs;
    }

    public List<Fournisseur> getFournisseursAvecService(String service) {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs WHERE actif = TRUE AND (type_service = ? OR type_service = 'Eau et Électricité') ORDER BY nom";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, service);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                fournisseurs.add(mapResultSetToFournisseur(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération fournisseurs avec service: " + e.getMessage());
            e.printStackTrace();
        }
        return fournisseurs;
    }

    public Fournisseur getFournisseurParId(int id) {
        String sql = "SELECT * FROM fournisseurs WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToFournisseur(rs);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération fournisseur: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private Fournisseur mapResultSetToFournisseur(ResultSet rs) throws SQLException {
        Fournisseur fournisseur = new Fournisseur();
        fournisseur.setId(rs.getInt("id"));
        fournisseur.setNom(rs.getString("nom"));
        fournisseur.setTypeService(TypeService.fromString(rs.getString("type_service")));
        fournisseur.setDescription(rs.getString("description"));
        fournisseur.setActif(rs.getBoolean("actif"));

        Timestamp dateCreation = rs.getTimestamp("date_creation");
        if (dateCreation != null) {
            fournisseur.setDateCreation(dateCreation.toLocalDateTime());
        }

        return fournisseur;
    }
}