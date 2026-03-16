package com.facturix.facturixapp.dao;

import com.facturix.facturixapp.model.Contrat;
import com.facturix.facturixapp.model.TypeAbonnement;
import com.facturix.facturixapp.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ContratDAO {
    private final Connection connection;

    public ContratDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    public boolean ajouterContrat(Contrat contrat) {
        // Récupérer le montant depuis le type d'abonnement
        double montant = 0.0;
        if (contrat.getTypeAbonnement() != null) {
            montant = contrat.getTypeAbonnement().getPrix();
        } else {
            // Si pas de type abonnement chargé, récupérer le prix depuis la base
            TypeAbonnementDAO typeDAO = new TypeAbonnementDAO();
            TypeAbonnement type = typeDAO.getTypeAbonnementParId(contrat.getTypeAbonnementId());
            if (type != null) {
                montant = type.getPrix();
            }
        }
        
        // Essayer d'abord avec la colonne notes et montant
        String sqlWithNotesAndMontant = "INSERT INTO contrats (client_id, type_abonnement_id, numero_telephone, " +
                "date_debut, date_fin, duree_en_mois, statut, notes, montant) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        // Version avec montant mais sans notes
        String sqlWithMontantOnly = "INSERT INTO contrats (client_id, type_abonnement_id, numero_telephone, " +
                "date_debut, date_fin, duree_en_mois, statut, montant) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        // Version de secours sans notes ni montant
        String sqlBasic = "INSERT INTO contrats (client_id, type_abonnement_id, numero_telephone, " +
                "date_debut, date_fin, duree_en_mois, statut) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        // Essayer d'abord avec notes et montant
        try (PreparedStatement stmt = connection.prepareStatement(sqlWithNotesAndMontant, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, contrat.getClientId());
            stmt.setInt(2, contrat.getTypeAbonnementId());
            stmt.setString(3, contrat.getNumeroTelephone());
            stmt.setDate(4, Date.valueOf(contrat.getDateDebut()));
            stmt.setDate(5, Date.valueOf(contrat.getDateFin()));
            stmt.setInt(6, contrat.getDureeEnMois());
            stmt.setString(7, contrat.getStatut().getLibelle());
            stmt.setString(8, contrat.getNotes() != null ? contrat.getNotes() : "");
            stmt.setDouble(9, montant);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    contrat.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("⚠ Essai avec montant seulement: " + e.getMessage());
            
            // Essayer avec montant mais sans notes
            try (PreparedStatement stmt = connection.prepareStatement(sqlWithMontantOnly, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, contrat.getClientId());
                stmt.setInt(2, contrat.getTypeAbonnementId());
                stmt.setString(3, contrat.getNumeroTelephone());
                stmt.setDate(4, Date.valueOf(contrat.getDateDebut()));
                stmt.setDate(5, Date.valueOf(contrat.getDateFin()));
                stmt.setInt(6, contrat.getDureeEnMois());
                stmt.setString(7, contrat.getStatut().getLibelle());
                stmt.setDouble(8, montant);

                int affectedRows = stmt.executeUpdate();

                if (affectedRows > 0) {
                    ResultSet generatedKeys = stmt.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        contrat.setId(generatedKeys.getInt(1));
                    }
                    return true;
                }
            } catch (SQLException e2) {
                System.err.println("⚠ Essai sans notes ni montant: " + e2.getMessage());
                
                // Dernière tentative sans notes ni montant
                try (PreparedStatement stmt = connection.prepareStatement(sqlBasic, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setInt(1, contrat.getClientId());
                    stmt.setInt(2, contrat.getTypeAbonnementId());
                    stmt.setString(3, contrat.getNumeroTelephone());
                    stmt.setDate(4, Date.valueOf(contrat.getDateDebut()));
                    stmt.setDate(5, Date.valueOf(contrat.getDateFin()));
                    stmt.setInt(6, contrat.getDureeEnMois());
                    stmt.setString(7, contrat.getStatut().getLibelle());

                    int affectedRows = stmt.executeUpdate();

                    if (affectedRows > 0) {
                        ResultSet generatedKeys = stmt.getGeneratedKeys();
                        if (generatedKeys.next()) {
                            contrat.setId(generatedKeys.getInt(1));
                        }
                        return true;
                    }
                } catch (SQLException e3) {
                    System.err.println("✗ Erreur ajout contrat: " + e3.getMessage());
                }
            }
        }
        return false;
    }

    public boolean modifierContrat(Contrat contrat) {
        // Essayer d'abord avec la colonne notes
        String sqlWithNotes = "UPDATE contrats SET client_id = ?, type_abonnement_id = ?, " +
                "numero_telephone = ?, date_debut = ?, date_fin = ?, duree_en_mois = ?, " +
                "statut = ?, notes = ? WHERE id = ?";
        
        // Version de secours sans la colonne notes
        String sqlWithoutNotes = "UPDATE contrats SET client_id = ?, type_abonnement_id = ?, " +
                "numero_telephone = ?, date_debut = ?, date_fin = ?, duree_en_mois = ?, " +
                "statut = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sqlWithNotes)) {
            stmt.setInt(1, contrat.getClientId());
            stmt.setInt(2, contrat.getTypeAbonnementId());
            stmt.setString(3, contrat.getNumeroTelephone());
            stmt.setDate(4, Date.valueOf(contrat.getDateDebut()));
            stmt.setDate(5, Date.valueOf(contrat.getDateFin()));
            stmt.setInt(6, contrat.getDureeEnMois());
            stmt.setString(7, contrat.getStatut().getLibelle());
            stmt.setString(8, contrat.getNotes() != null ? contrat.getNotes() : "");
            stmt.setInt(9, contrat.getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✓ Contrat modifié avec notes (ID: " + contrat.getId() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("⚠ Colonne 'notes' non trouvée, essai sans notes: " + e.getMessage());
            
            // Essayer sans la colonne notes
            try (PreparedStatement stmt = connection.prepareStatement(sqlWithoutNotes)) {
                stmt.setInt(1, contrat.getClientId());
                stmt.setInt(2, contrat.getTypeAbonnementId());
                stmt.setString(3, contrat.getNumeroTelephone());
                stmt.setDate(4, Date.valueOf(contrat.getDateDebut()));
                stmt.setDate(5, Date.valueOf(contrat.getDateFin()));
                stmt.setInt(6, contrat.getDureeEnMois());
                stmt.setString(7, contrat.getStatut().getLibelle());
                stmt.setInt(8, contrat.getId());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows > 0) {
                    System.out.println("✓ Contrat modifié sans notes (ID: " + contrat.getId() + ")");
                    return true;
                }
            } catch (SQLException e2) {
                System.err.println("✗ Erreur modification contrat: " + e2.getMessage());
            }
        }
        return false;
    }

    public boolean supprimerContrat(int id) {
        String sql = "DELETE FROM contrats WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✓ Contrat supprimé (ID: " + id + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur suppression contrat: " + e.getMessage());
        }
        return false;
    }

    public Contrat getContratParId(int id) {
        String sql = "SELECT c.*, " +
                "CONCAT(cl.nom, ' ', cl.prenom) as client_nom, " +
                "ta.nom as forfait_nom, ta.operateur, ta.prix_base as prix " +
                "FROM contrats c " +
                "LEFT JOIN clients cl ON c.client_id = cl.id " +
                "LEFT JOIN types_abonnement ta ON c.type_abonnement_id = ta.id " +
                "WHERE c.id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToContrat(rs);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération contrat: " + e.getMessage());
        }
        return null;
    }

    public List<Contrat> getTousLesContrats() {
        List<Contrat> contrats = new ArrayList<>();
        String sql = "SELECT c.*, " +
                "CONCAT(cl.nom, ' ', cl.prenom) as client_nom, " +
                "ta.nom as forfait_nom, ta.operateur, ta.prix_base as prix " +
                "FROM contrats c " +
                "LEFT JOIN clients cl ON c.client_id = cl.id " +
                "LEFT JOIN types_abonnement ta ON c.type_abonnement_id = ta.id " +
                "ORDER BY c.date_debut DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                contrats.add(mapResultSetToContrat(rs));
            }
            System.out.println("✓ " + contrats.size() + " contrat(s) récupéré(s)");
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération contrats: " + e.getMessage());
            e.printStackTrace();
        }
        return contrats;
    }

    public List<Contrat> getContratsParStatut(Contrat.Statut statut) {
        List<Contrat> contrats = new ArrayList<>();
        String sql = "SELECT c.*, " +
                "CONCAT(cl.nom, ' ', cl.prenom) as client_nom, " +
                "ta.nom as forfait_nom, ta.operateur, ta.prix_base as prix " +
                "FROM contrats c " +
                "LEFT JOIN clients cl ON c.client_id = cl.id " +
                "LEFT JOIN types_abonnement ta ON c.type_abonnement_id = ta.id " +
                "WHERE c.statut = ? " +
                "ORDER BY c.date_debut DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, statut.getLibelle());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                contrats.add(mapResultSetToContrat(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération contrats par statut: " + e.getMessage());
        }
        return contrats;
    }

    public List<Contrat> getContratsProchesExpiration(int joursAvant) {
        List<Contrat> contrats = new ArrayList<>();
        String sql = "SELECT c.*, " +
                "CONCAT(cl.nom, ' ', cl.prenom) as client_nom, " +
                "ta.nom as forfait_nom, ta.operateur, ta.prix_base as prix " +
                "FROM contrats c " +
                "LEFT JOIN clients cl ON c.client_id = cl.id " +
                "LEFT JOIN types_abonnement ta ON c.type_abonnement_id = ta.id " +
                "WHERE c.statut = 'Actif' " +
                "AND c.date_fin BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY) " +
                "ORDER BY c.date_fin ASC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, joursAvant);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                contrats.add(mapResultSetToContrat(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur récupération contrats proches expiration: " + e.getMessage());
        }
        return contrats;
    }

    public void mettreAJourStatuts() {
        String sql = "UPDATE contrats SET statut = 'Expiré' " +
                "WHERE date_fin < CURDATE() AND statut = 'Actif'";

        try (Statement stmt = connection.createStatement()) {
            int affectedRows = stmt.executeUpdate(sql);
            if (affectedRows > 0) {
                System.out.println("✓ " + affectedRows + " contrat(s) expiré(s)");
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur mise à jour statuts: " + e.getMessage());
        }
    }

    public int compterContrats() {
        String sql = "SELECT COUNT(*) FROM contrats";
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

    public int compterContratsParStatut(Contrat.Statut statut) {
        String sql = "SELECT COUNT(*) FROM contrats WHERE statut = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, statut.getLibelle());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur comptage contrats par statut: " + e.getMessage());
        }
        return 0;
    }

    private Contrat mapResultSetToContrat(ResultSet rs) throws SQLException {
        Contrat contrat = new Contrat();
        contrat.setId(rs.getInt("id"));
        contrat.setClientId(rs.getInt("client_id"));
        contrat.setTypeAbonnementId(rs.getInt("type_abonnement_id"));
        contrat.setNumeroTelephone(rs.getString("numero_telephone"));
        contrat.setDateDebut(rs.getDate("date_debut").toLocalDate());
        contrat.setDateFin(rs.getDate("date_fin").toLocalDate());
        contrat.setDureeEnMois(rs.getInt("duree_en_mois"));
        contrat.setStatut(Contrat.Statut.fromString(rs.getString("statut")));

        // Essayer de récupérer les notes si la colonne existe
        try {
            String notes = rs.getString("notes");
            contrat.setNotes(notes != null ? notes : "");
        } catch (SQLException e) {
            // Colonne notes non disponible, utiliser une valeur par défaut
            contrat.setNotes("");
        }

        // FORCER la récupération du nom client
        try {
            String clientNom = rs.getString("client_nom");
            contrat.setClientNom(clientNom != null ? clientNom : "Client inconnu");
            System.out.println("Client nom récupéré: " + clientNom);
        } catch (SQLException e) {
            contrat.setClientNom("Client inconnu");
            System.out.println("ERREUR récupération client_nom: " + e.getMessage());
        }

        // FORCER la récupération du type abonnement
        try {
            TypeAbonnement typeAbonnement = new TypeAbonnement();
            typeAbonnement.setId(rs.getInt("type_abonnement_id"));
            
            String forfaitNom = rs.getString("forfait_nom");
            String operateur = rs.getString("operateur");
            double prix = rs.getDouble("prix");
            
            typeAbonnement.setNom(forfaitNom != null ? forfaitNom : "Forfait inconnu");
            typeAbonnement.setOperateur(operateur != null ? operateur : "Opérateur inconnu");
            typeAbonnement.setPrix(prix);
            
            contrat.setTypeAbonnement(typeAbonnement);
            
            System.out.println("Type abonnement récupéré: " + forfaitNom + " - " + operateur);
        } catch (SQLException e) {
            // Créer un type abonnement par défaut
            TypeAbonnement typeDefaut = new TypeAbonnement();
            typeDefaut.setNom("Forfait inconnu");
            typeDefaut.setOperateur("Opérateur inconnu");
            typeDefaut.setPrix(0.0);
            contrat.setTypeAbonnement(typeDefaut);
            
            System.out.println("ERREUR récupération type abonnement: " + e.getMessage());
        }

        return contrat;
    }
    public boolean renouvelerContrat(int contratId, int nouvelleduree) {
        String sql = "UPDATE contrats SET date_fin = DATE_ADD(date_fin, INTERVAL ? MONTH), " +
                "duree_en_mois = duree_en_mois + ?, statut = 'Actif' " +
                "WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, nouvelleduree);
            stmt.setInt(2, nouvelleduree);
            stmt.setInt(3, contratId);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✓ Contrat renouvelé (ID: " + contratId + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur renouvellement contrat: " + e.getMessage());
        }
        return false;
    }
}