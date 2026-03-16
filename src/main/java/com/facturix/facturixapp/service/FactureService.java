package com.facturix.facturixapp.service;

import com.facturix.facturixapp.dao.FactureDAO;
import com.facturix.facturixapp.dao.ClientDAO;
import com.facturix.facturixapp.dao.FournisseurDAO;
import com.facturix.facturixapp.model.Facture;
import com.facturix.facturixapp.model.Facture.StatutFacture;
import java.util.List;


public class FactureService {
    
    private FactureDAO daoFacture;
    private ClientDAO daoClient;
    private FournisseurDAO daoFournisseur;
    
    public FactureService() {
        this.daoFacture = new FactureDAO();
        this.daoClient = new ClientDAO();
        this.daoFournisseur = new FournisseurDAO();
    }
    
 
    public boolean ajouterFacture(Facture facture) {
        if (facture == null) {
            return false;
        }
        
   
        if (facture.getClientId() > 0) {
            if (daoClient.getClientParId(facture.getClientId()) == null) {
                return false;
            }
        }
        
    
        if (facture.getFournisseurId() > 0) {
            if (daoFournisseur.getFournisseurParId(facture.getFournisseurId()) == null) {
                return false;
            }
        }
        
        return daoFacture.ajouterFacture(facture);
    }
  
    public boolean modifierFacture(Facture facture) {
        if (facture == null || facture.getId() == null) {
            return false;
        }
        return daoFacture.modifierFacture(facture);
    }
    
 
    public boolean supprimerFacture(int factureId) {
        return daoFacture.supprimerFacture(factureId);
    }
    

    public Facture getFactureParId(int factureId) {
        return daoFacture.getFactureParId(factureId);
    }
    
 
    public List<Facture> getToutesLesFactures() {
        return daoFacture.getToutesLesFactures();
    }
    

    public List<Facture> getFacturesParStatut(StatutFacture statut) {
        return daoFacture.getFacturesParStatut(statut);
    }

    public List<Facture> getFacturesParClient(int clientId) {
        return daoFacture.getFacturesParClient(clientId);
    }
 
    public boolean payerFacture(int factureId) {
        Facture facture = getFactureParId(factureId);
        if (facture == null) {
            return false;
        }
        
        facture.setStatut(StatutFacture.PAYEE);
        return modifierFacture(facture);
    }

    public boolean annulerFacture(int factureId) {
        Facture facture = getFactureParId(factureId);
        if (facture == null) {
            return false;
        }
        
        facture.setStatut(StatutFacture.EN_ATTENTE); // Remettre en attente
        return modifierFacture(facture);
    }
  
    public int compterFactures() {
        return daoFacture.compterFactures();
    }
   
    public double calculerMontantTotal() {
      
        return 0.0;
    }
}
