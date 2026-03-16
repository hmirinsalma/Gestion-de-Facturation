package com.facturix.facturixapp.test;

import com.facturix.facturixapp.dao.TypeRechargeDAO;
import com.facturix.facturixapp.model.TypeRecharge;
import com.facturix.facturixapp.service.ClientService;
import com.facturix.facturixapp.service.RechargeService;
import com.facturix.facturixapp.model.Client;
import com.facturix.facturixapp.model.Recharge;

import java.time.LocalDate;
import java.util.List;

/**
 * Classe de test pour valider la correction du problème de recharge
 */
public class TestRechargeCreation {
    
    public static void main(String[] args) {
        System.out.println("=== TEST CORRECTION RECHARGE ===");
        
        testTypeRechargeCreation();
        testClientCreation();
        testRechargeComplete();
        
        System.out.println("=== FIN TESTS ===");
    }
    
    /**
     * Test de création de type de recharge
     */
    public static void testTypeRechargeCreation() {
        System.out.println("\n--- Test Création Type Recharge ---");
        
        try {
            TypeRechargeDAO typeDAO = new TypeRechargeDAO();
            
            // Créer un type de test
            TypeRecharge testType = new TypeRecharge();
            testType.setCategorie("Test");
            testType.setTypeCarte("TestCarte");
            testType.setDescription("Type de test");
            testType.setMontant(100.0);
            testType.setActif(true);
            
            boolean resultat = typeDAO.ajouterTypeRecharge(testType);
            
            if (resultat && testType.getId() != null) {
                System.out.println("✅ Type recharge créé avec ID: " + testType.getId());
                
                // Vérifier qu'il existe
                List<TypeRecharge> types = typeDAO.getTousLesTypes();
                boolean trouve = types.stream().anyMatch(t -> t.getId().equals(testType.getId()));
                
                if (trouve) {
                    System.out.println("✅ Type recharge trouvé dans la liste");
                } else {
                    System.out.println("❌ Type recharge non trouvé dans la liste");
                }
                
            } else {
                System.out.println("❌ Échec création type recharge");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Erreur test type recharge: " + e.getMessage());
        }
    }
    
    /**
     * Test de création de client
     */
    public static void testClientCreation() {
        System.out.println("\n--- Test Création Client ---");
        
        try {
            ClientService clientService = new ClientService();
            
            // Créer un client de test
            Client testClient = new Client();
            testClient.setNom("TestNom");
            testClient.setPrenom("TestPrenom");
            testClient.setTelephone("0600000001");
            testClient.setEmail("test@correction.com");
            testClient.setStatut(Client.StatutClient.ACTIF);
            
            boolean resultat = clientService.ajouterClient(testClient);
            
            if (resultat && testClient.getId() != null) {
                System.out.println("✅ Client créé avec ID: " + testClient.getId());
                
                // Vérifier qu'il existe
                Client clientRecupere = clientService.getClientParId(testClient.getId());
                if (clientRecupere != null) {
                    System.out.println("✅ Client récupéré: " + clientRecupere.getNomComplet());
                } else {
                    System.out.println("❌ Client non trouvé");
                }
                
            } else {
                System.out.println("❌ Échec création client");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Erreur test client: " + e.getMessage());
        }
    }
    
    /**
     * Test complet de création de recharge
     */
    public static void testRechargeComplete() {
        System.out.println("\n--- Test Création Recharge Complète ---");
        
        try {
            ClientService clientService = new ClientService();
            RechargeService rechargeService = new RechargeService();
            TypeRechargeDAO typeDAO = new TypeRechargeDAO();
            
            // 1. Créer un client
            Client client = new Client();
            client.setNom("ClientRecharge");
            client.setPrenom("Test");
            client.setTelephone("0600000002");
            client.setStatut(Client.StatutClient.ACTIF);
            
            if (clientService.ajouterClient(client)) {
                System.out.println("✅ Client créé pour recharge: " + client.getId());
                
                // 2. Créer un type de recharge
                TypeRecharge type = new TypeRecharge();
                type.setCategorie("Tramway");
                type.setTypeCarte("Etudiant");
                type.setDescription("Test Tramway Etudiant");
                type.setMontant(150.0);
                type.setActif(true);
                
                if (typeDAO.ajouterTypeRecharge(type)) {
                    System.out.println("✅ Type recharge créé: " + type.getId());
                    
                    // 3. Créer la recharge
                    Recharge recharge = new Recharge();
                    recharge.setClientId(client.getId());
                    recharge.setTypeRechargeId(type.getId());
                    recharge.setNumeroCarte("TEST123456");
                    recharge.setMontant(150.0);
                    recharge.setDateRecharge(LocalDate.now());
                    recharge.setReference("TEST-" + System.currentTimeMillis());
                    recharge.setStatut(Recharge.Statut.EFFECTUEE);
                    
                    if (rechargeService.ajouterRecharge(recharge)) {
                        System.out.println("✅ Recharge créée avec succès: " + recharge.getId());
                        System.out.println("🎉 TEST COMPLET RÉUSSI !");
                    } else {
                        System.out.println("❌ Échec création recharge");
                    }
                } else {
                    System.out.println("❌ Échec création type recharge");
                }
            } else {
                System.out.println("❌ Échec création client");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Erreur test complet: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
