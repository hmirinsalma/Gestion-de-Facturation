package com.facturix.facturixapp.model;

import java.time.LocalDate;


public class Paiement {
    private Integer id;
    private Integer contratId;
    private Double montant;
    private LocalDate datePaiement;
    private String reference;
    private Statut statut;
    private LocalDate dateCreation;

    public enum Statut {
        PAYE("Payé"),
        EN_ATTENTE("En attente"),
        ECHOUE("Échoué");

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
            return EN_ATTENTE;
        }
    }

    // Constructeur
    public Paiement() {
    }

    // Getters et Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getContratId() {
        return contratId;
    }

    public void setContratId(Integer contratId) {
        this.contratId = contratId;
    }

    public Double getMontant() {
        return montant;
    }

    public void setMontant(Double montant) {
        this.montant = montant;
    }

    public LocalDate getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDate datePaiement) {
        this.datePaiement = datePaiement;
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

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    @Override
    public String toString() {
        return "Paiement{" +
                "id=" + id +
                ", montant=" + montant +
                ", datePaiement=" + datePaiement +
                ", statut=" + statut +
                '}';
    }
}