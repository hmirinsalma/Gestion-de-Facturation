package com.facturix.facturixapp.model;

import java.time.LocalDate;


public class Contrat {
    private Integer id;
    private Integer clientId;
    private String clientNom;
    private Integer typeAbonnementId;
    private TypeAbonnement typeAbonnement;
    private String numeroTelephone;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Integer dureeEnMois;
    private Statut statut;
    private String notes;
    private LocalDate dateCreation;
    private LocalDate dateModification;

    public enum Statut {
        ACTIF("Actif"),
        EXPIRE("Expiré"),
        SUSPENDU("Suspendu");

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
            return ACTIF;
        }
    }

  
    public Contrat() {
    }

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

    public Integer getTypeAbonnementId() {
        return typeAbonnementId;
    }

    public void setTypeAbonnementId(Integer typeAbonnementId) {
        this.typeAbonnementId = typeAbonnementId;
    }

    public TypeAbonnement getTypeAbonnement() {
        return typeAbonnement;
    }

    public void setTypeAbonnement(TypeAbonnement typeAbonnement) {
        this.typeAbonnement = typeAbonnement;
    }

    public String getNumeroTelephone() {
        return numeroTelephone;
    }

    public void setNumeroTelephone(String numeroTelephone) {
        this.numeroTelephone = numeroTelephone;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public Integer getDureeEnMois() {
        return dureeEnMois;
    }

    public void setDureeEnMois(Integer dureeEnMois) {
        this.dureeEnMois = dureeEnMois;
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
        return "Contrat{" +
                "id=" + id +
                ", clientNom='" + clientNom + '\'' +
                ", numeroTelephone='" + numeroTelephone + '\'' +
                ", statut=" + statut +
                '}';
    }
}