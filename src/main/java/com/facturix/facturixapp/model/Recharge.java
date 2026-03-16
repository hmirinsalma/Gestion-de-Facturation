package com.facturix.facturixapp.model;

import java.time.LocalDate;


public class Recharge {
    private Integer id;
    private Integer clientId;
    private String clientNom;
    private Integer typeRechargeId;
    private TypeRecharge typeRecharge;
    private String numeroCarte;
    private String numeroTelephone;
    private Double montant;
    private LocalDate dateRecharge;
    private String reference;
    private Statut statut;
    private String notes;
    private LocalDate dateCreation;
    private LocalDate dateModification;

    public enum Statut {
        EFFECTUEE("Effectuée"),
        EN_ATTENTE("En attente"),
        ANNULEE("Annulée");

        private final String libelle;

        Statut(String libelle) {
            this.libelle = libelle;
        }

        public String getLibelle() {
            return libelle;
        }

        public static Statut fromString(String text) {
            for (Statut s : Statut.values()) {
                if (s.libelle.equalsIgnoreCase(text)) {
                    return s;
                }
            }
            return EFFECTUEE;
        }
    }

    // Constructeur
    public Recharge() {
    }

    // Getters et Setters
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

    public Integer getTypeRechargeId() {
        return typeRechargeId;
    }

    public void setTypeRechargeId(Integer typeRechargeId) {
        this.typeRechargeId = typeRechargeId;
    }

    public TypeRecharge getTypeRecharge() {
        return typeRecharge;
    }

    public void setTypeRecharge(TypeRecharge typeRecharge) {
        this.typeRecharge = typeRecharge;
    }

    public String getNumeroCarte() {
        return numeroCarte;
    }

    public void setNumeroCarte(String numeroCarte) {
        this.numeroCarte = numeroCarte;
    }

    public String getNumeroTelephone() {
        return numeroTelephone;
    }

    public void setNumeroTelephone(String numeroTelephone) {
        this.numeroTelephone = numeroTelephone;
    }

    public Double getMontant() {
        return montant;
    }

    public void setMontant(Double montant) {
        this.montant = montant;
    }

    public LocalDate getDateRecharge() {
        return dateRecharge;
    }

    public void setDateRecharge(LocalDate dateRecharge) {
        this.dateRecharge = dateRecharge;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDate getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDate dateModification) {
        this.dateModification = dateModification;
    }

    @Override
    public String toString() {
        return "Recharge{" +
                "id=" + id +
                ", clientNom='" + clientNom + '\'' +
                ", montant=" + montant +
                ", statut=" + statut +
                '}';
    }
}