package com.facturix.facturixapp.dao;

import com.facturix.facturixapp.model.TypeRecharge;
import com.facturix.facturixapp.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TypeRechargeDAO {
    private final Connection connection;

    public TypeRechargeDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    public List<TypeRecharge> getTousLesTypes() {
        List<TypeRecharge> types = new ArrayList<>();
        String sql = "SELECT * FROM types_recharge WHERE actif = TRUE ORDER BY categorie, montant";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                types.add(mapResultSetToTypeRecharge(rs));
            }
            System.out.println("✓ " + types.size() + " type(s) de recharge récupéré(s)");
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération types recharge: " + e.getMessage());
        }
        return types;
    }

    public List<TypeRecharge> getTypesParCategorie(String categorie) {
        List<TypeRecharge> types = new ArrayList<>();
        String sql = "SELECT * FROM types_recharge WHERE categorie = ? AND actif = TRUE ORDER BY montant";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, categorie);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                types.add(mapResultSetToTypeRecharge(rs));
            }
            System.out.println("✓ " + types.size() + " type(s) pour " + categorie);
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération types par catégorie: " + e.getMessage());
        }
        return types;
    }

    public List<TypeRecharge> getTypesParCategorieEtType(String categorie, String typeCarte) {
        List<TypeRecharge> types = new ArrayList<>();
        String sql = "SELECT * FROM types_recharge WHERE categorie = ? AND type_carte = ? AND actif = TRUE ORDER BY montant";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, categorie);
            stmt.setString(2, typeCarte);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                types.add(mapResultSetToTypeRecharge(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération types: " + e.getMessage());
        }
        return types;
    }

    public List<TypeRecharge> getRechargesTelephoneParOperateur(String operateur) {
        List<TypeRecharge> types = new ArrayList<>();
        String sql = "SELECT * FROM types_recharge WHERE categorie = 'Telephone' AND operateur = ? AND actif = TRUE ORDER BY montant";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, operateur);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                types.add(mapResultSetToTypeRecharge(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération recharges téléphone: " + e.getMessage());
        }
        return types;
    }

    /**
     * Ajouter un nouveau type de recharge
     */
    public boolean ajouterTypeRecharge(TypeRecharge typeRecharge) {
        String sql = "INSERT INTO types_recharge (categorie, type_carte, operateur, montant, description, actif) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, typeRecharge.getCategorie());
            stmt.setString(2, typeRecharge.getTypeCarte());
            stmt.setString(3, typeRecharge.getOperateur());
            stmt.setDouble(4, typeRecharge.getMontant());
            stmt.setString(5, typeRecharge.getDescription());
            stmt.setBoolean(6, typeRecharge.getActif());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    typeRecharge.setId(generatedKeys.getInt(1));
                }
                System.out.println("✓ Type recharge ajouté: " + typeRecharge.getDescription());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur ajout type recharge: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    private TypeRecharge mapResultSetToTypeRecharge(ResultSet rs) throws SQLException {
        TypeRecharge type = new TypeRecharge();
        type.setId(rs.getInt("id"));
        type.setCategorie(rs.getString("categorie"));
        type.setTypeCarte(rs.getString("type_carte"));
        type.setOperateur(rs.getString("operateur"));
        type.setMontant(rs.getDouble("montant"));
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