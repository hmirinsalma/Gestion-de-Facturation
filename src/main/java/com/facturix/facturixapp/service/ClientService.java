package com.facturix.facturixapp.service;

import com.facturix.facturixapp.dao.ClientDAO;
import com.facturix.facturixapp.model.Client;
import com.facturix.facturixapp.model.Client.StatutClient;
import java.util.List;


public class ClientService {
    
    private ClientDAO dao;
    
    public ClientService() {
        this.dao = new ClientDAO();
    }
    
 
    public boolean ajouterClient(Client client) {
        // Vérifications de base
        if (client == null || client.getNom() == null || client.getPrenom() == null) {
            return false;
        }
        
        return dao.ajouterClient(client);
    }
    

    public boolean modifierClient(Client client) {
        if (client == null || client.getId() == null) {
            return false;
        }
        
        return dao.modifierClient(client);
    }

    public boolean supprimerClient(int clientId) {
        return dao.supprimerClient(clientId);
    }
    
   
    public Client getClientParId(int clientId) {
        return dao.getClientParId(clientId);
    }
  
    public List<Client> getTousLesClients() {
        return dao.getTousLesClients();
    }
    
  
    public List<Client> rechercherClients(String recherche) {
        return dao.rechercherClients(recherche);
    }
   
    public List<Client> getClientsParStatut(StatutClient statut) {
        return dao.getClientsParStatut(statut);
    }
    
 
    public int compterClients() {
        return dao.compterClients();
    }
    
  
    public int compterClientsParStatut(StatutClient statut) {
        return dao.compterClientsParStatut(statut);
    }
    
  
    public boolean clientADejaUnAbonnementActif(int clientId) {
        return dao.clientADejaUnAbonnementActif(clientId);
    }
}