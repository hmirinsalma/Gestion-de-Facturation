package com.facturix.facturixapp.dao;

import com.facturix.facturixapp.model.Client;
import com.facturix.facturixapp.model.Client.StatutClient;
import com.facturix.facturixapp.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ClientDAO {
    private final Connection connection;

    public ClientDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Ajouter un client
     */
    public boolean ajouterClient(Client client) {
        String sql = "INSERT INTO clients (nom, prenom, telephone, email, adresse, statut) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, client.getNom());
            stmt.setString(2, client.getPrenom());
            stmt.setString(3, client.getTelephone());
            stmt.setString(4, client.getEmail());
            stmt.setString(5, client.getAdresse());
            stmt.setString(6, client.getStatut().getLibelle());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    client.setId(generatedKeys.getInt(1));
                }
                System.out.println("✓ Client ajouté: " + client.getNomComplet());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur ajout: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean modifierClient(Client client) {
        String sql = "UPDATE clients SET nom = ?, prenom = ?, telephone = ?, email = ?, adresse = ?, statut = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, client.getNom());
            stmt.setString(2, client.getPrenom());
            stmt.setString(3, client.getTelephone());
            stmt.setString(4, client.getEmail());
            stmt.setString(5, client.getAdresse());
            stmt.setString(6, client.getStatut().getLibelle());
            stmt.setInt(7, client.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✓ Client modifié: " + client.getNomComplet());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur modification: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }


    public boolean supprimerClient(int clientId) {
        String sql = "DELETE FROM clients WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, clientId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✓ Client supprimé (ID: " + clientId + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur suppression: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }


    public Client getClientParId(int clientId) {
        String sql = "SELECT * FROM clients WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToClient(rs);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }


    public List<Client> getTousLesClients() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients ORDER BY nom, prenom";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération: " + e.getMessage());
            e.printStackTrace();
        }
        return clients;
    }


    public List<Client> rechercherClients(String recherche) {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients WHERE nom LIKE ? OR prenom LIKE ? OR email LIKE ? ORDER BY nom, prenom";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String pattern = "%" + recherche + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur recherche: " + e.getMessage());
            e.printStackTrace();
        }
        return clients;
    }


    public List<Client> getClientsParStatut(StatutClient statut) {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients WHERE statut = ? ORDER BY nom, prenom";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, statut.getLibelle());

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur filtrage: " + e.getMessage());
            e.printStackTrace();
        }
        return clients;
    }


    public int compterClients() {
        String sql = "SELECT COUNT(*) FROM clients";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage: " + e.getMessage());
        }
        return 0;
    }


    public int compterClientsParStatut(StatutClient statut) {
        String sql = "SELECT COUNT(*) FROM clients WHERE statut = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, statut.getLibelle());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage: " + e.getMessage());
        }
        return 0;
    }


    public boolean emailExiste(String email, Integer excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM clients WHERE email = ?"
                : "SELECT COUNT(*) FROM clients WHERE email = ? AND id != ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            if (excludeId != null) {
                stmt.setInt(2, excludeId);
            }

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur vérification email: " + e.getMessage());
        }
        return false;
    }


    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setId(rs.getInt("id"));
        client.setNom(rs.getString("nom"));
        client.setPrenom(rs.getString("prenom"));
        client.setTelephone(rs.getString("telephone"));
        client.setEmail(rs.getString("email"));
        client.setAdresse(rs.getString("adresse"));
        client.setStatut(StatutClient.fromString(rs.getString("statut")));

        Timestamp dateCreation = rs.getTimestamp("date_creation");
        if (dateCreation != null) {
            client.setDateCreation(dateCreation.toLocalDateTime());
        }

        Timestamp dateModification = rs.getTimestamp("date_modification");
        if (dateModification != null) {
            client.setDateModification(dateModification.toLocalDateTime());
        }

        return client;
    }


    public boolean clientADejaUnAbonnementActif(int clientId) {
        String sql = "SELECT COUNT(*) FROM contrats WHERE client_id = ? AND statut = 'Actif'";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur vérification abonnement: " + e.getMessage());
        }
        return false;
    }
}