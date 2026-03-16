package com.facturix.facturixapp.model;

import java.time.LocalDate;


public class TypeRecharge {
    private Integer id;
    private String categorie; // Tramway, Bus, Telephone
    private String typeCarte; // Etudiant, Normale, Salarie, Recharge
    private String operateur; // Pour téléphone: Maroc Telecom, Orange, Inwi
    private Double montant;
    private String description;
    private Boolean actif;
    private LocalDate dateCreation;

    // Constructeur
    public TypeRecharge() {
    }

    // Getters et Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getTypeCarte() {
        return typeCarte;
    }

    public void setTypeCarte(String typeCarte) {
        this.typeCarte = typeCarte;
    }

    public String getOperateur() {
        return operateur;
    }

    public void setOperateur(String operateur) {
        this.operateur = operateur;
    }

    public Double getMontant() {
        return montant;
    }

    public void setMontant(Double montant) {
        this.montant = montant;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    @Override
    public String toString() {
        if (categorie != null && categorie.equals("Telephone")) {
            return operateur + " - " + montant + " DH";
        }
        return description + " - " + montant + " DH";
    }
}