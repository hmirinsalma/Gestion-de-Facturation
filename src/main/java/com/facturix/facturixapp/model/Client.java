package com.facturix.facturixapp.model;

import java.time.LocalDateTime;


public class Client {
    private Integer id;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private String adresse;
    private StatutClient statut;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;

    public Client() {
        this.statut = StatutClient.ACTIF;
    }

    public Client(String nom, String prenom, String telephone, String email, String adresse) {
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.email = email;
        this.adresse = adresse;
        this.statut = StatutClient.ACTIF;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    // GETTERS ET SETTERS
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public StatutClient getStatut() {
        return statut;
    }

    public void setStatut(StatutClient statut) {
        this.statut = statut;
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

    @Override
    public String toString() {
        return "Client{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", statut=" + statut +
                '}';
    }

    /**
     * Énumération des statuts
     */
    public enum StatutClient {
        ACTIF("Actif"),
        INACTIF("Inactif"),
        SUSPENDU("Suspendu");

        private final String libelle;

        StatutClient(String libelle) {
            this.libelle = libelle;
        }

        public String getLibelle() {
            return libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }

        public static StatutClient fromString(String statut) {
            for (StatutClient s : StatutClient.values()) {
                if (s.libelle.equalsIgnoreCase(statut)) {
                    return s;
                }
            }
            return ACTIF;
        }
    }
}