package com.facturix.facturixapp.service;

import com.facturix.facturixapp.dao.RechargeDAO;
import com.facturix.facturixapp.dao.ClientDAO;
import com.facturix.facturixapp.model.Recharge;
import com.facturix.facturixapp.model.Client;
import java.util.List;


public class RechargeService {
    
    private RechargeDAO daoRecharge;
    private ClientDAO daoClient;
    
    public RechargeService() {
        this.daoRecharge = new RechargeDAO();
        this.daoClient = new ClientDAO();
    }
    

    public boolean ajouterRecharge(Recharge recharge) {
        if (recharge == null) {
            return false;
        }
        
        if (recharge.getClientId() <= 0) {
            return false;
        }
        
        if (recharge.getMontant() <= 0) {
            return false;
        }
        
  
        Client client = daoClient.getClientParId(recharge.getClientId());
        if (client == null) {
            return false;
        }
        
        return daoRecharge.ajouterRecharge(recharge);
    }
    
   
    public boolean supprimerRecharge(Integer id) {
        if (id == null || id <= 0) {
            return false;
        }
        
        return daoRecharge.supprimerRecharge(id);
    }
    
 
    public List<Recharge> getToutesLesRecharges() {
        return daoRecharge.getToutesLesRecharges();
    }

    public int compterRecharges() {
        return daoRecharge.compterRecharges();
    }
}
