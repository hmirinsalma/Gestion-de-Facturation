package com.facturix.facturixapp.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Facture {
    private Integer id;
    private Integer clientId;
    private String clientNom;
    private Integer fournisseurId;
    private String fournisseurNom;
    private String numeroCompteur;
    private TypeServiceFacture typeService;
    private Double montant;
    private String mois;
    private Integer annee;
    private LocalDate dateEcheance;
    private StatutFacture statut;
    private String referencePaiement;
    private LocalDate datePaiement;
    private String notes;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;

    public Facture() {
        this.statut = StatutFacture.EN_ATTENTE;
    }

    public boolean estEnRetard() {
        if (statut == StatutFacture.PAYEE || dateEcheance == null) return false;
        return dateEcheance.isBefore(LocalDate.now());
    }

    // GETTERS ET SETTERS
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public Integer getFournisseurId() {
        return fournisseurId;
    }

    public void setFournisseurId(Integer fournisseurId) {
        this.fournisseurId = fournisseurId;
    }

    public String getFournisseurNom() {
        return fournisseurNom;
    }

    public void setFournisseurNom(String fournisseurNom) {
        this.fournisseurNom = fournisseurNom;
    }

    public String getNumeroCompteur() {
        return numeroCompteur;
    }

    public void setNumeroCompteur(String numeroCompteur) {
        this.numeroCompteur = numeroCompteur;
    }

    public TypeServiceFacture getTypeService() {
        return typeService;
    }

    public void setTypeService(TypeServiceFacture typeService) {
        this.typeService = typeService;
    }

    public Double getMontant() {
        return montant;
    }

    public void setMontant(Double montant) {
        this.montant = montant;
    }

    public String getMois() {
        return mois;
    }

    public void setMois(String mois) {
        this.mois = mois;
    }

    public Integer getAnnee() {
        return annee;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }

    public LocalDate getDateEcheance() {
        return dateEcheance;
    }

    public void setDateEcheance(LocalDate dateEcheance) {
        this.dateEcheance = dateEcheance;
    }

    public StatutFacture getStatut() {
        return statut;
    }

    public void setStatut(StatutFacture statut) {
        this.statut = statut;
    }

    public String getReferencePaiement() {
        return referencePaiement;
    }

    public void setReferencePaiement(String referencePaiement) {
        this.referencePaiement = referencePaiement;
    }

    public LocalDate getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDate datePaiement) {
        this.datePaiement = datePaiement;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }

    public enum TypeServiceFacture {
        EAU("Eau"),
        ELECTRICITE("Électricité");

        private final String libelle;

        TypeServiceFacture(String libelle) {
            this.libelle = libelle;
        }

        public String getLibelle() {
            return libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }

        public static TypeServiceFacture fromString(String type) {
            for (TypeServiceFacture t : TypeServiceFacture.values()) {
                if (t.libelle.equalsIgnoreCase(type)) {
                    return t;
                }
            }
            return EAU;
        }
    }

    public enum StatutFacture {
        PAYEE("Payée"),
        EN_ATTENTE("En attente"),
        EN_RETARD("En retard");

        private final String libelle;

        StatutFacture(String libelle) {
            this.libelle = libelle;
        }

        public String getLibelle() {
            return libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }

        public static StatutFacture fromString(String statut) {
            for (StatutFacture s : StatutFacture.values()) {
                if (s.libelle.equalsIgnoreCase(statut)) {
                    return s;
                }
            }
            return EN_ATTENTE;
        }
    }
}