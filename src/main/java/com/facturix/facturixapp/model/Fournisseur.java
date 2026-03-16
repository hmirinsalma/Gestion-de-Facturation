package com.facturix.facturixapp.model;

import java.time.LocalDateTime;

public class Fournisseur {
    private Integer id;
    private String nom;
    private TypeService typeService;
    private String description;
    private Boolean actif;
    private LocalDateTime dateCreation;

    public Fournisseur() {
        this.actif = true;
    }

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

    public TypeService getTypeService() {
        return typeService;
    }

    public void setTypeService(TypeService typeService) {
        this.typeService = typeService;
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

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    @Override
    public String toString() {
        return nom;
    }

    public enum TypeService {
        EAU("Eau"),
        ELECTRICITE("Électricité"),
        EAU_ET_ELECTRICITE("Eau et Électricité");

        private final String libelle;

        TypeService(String libelle) {
            this.libelle = libelle;
        }

        public String getLibelle() {
            return libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }

        public static TypeService fromString(String type) {
            for (TypeService t : TypeService.values()) {
                if (t.libelle.equalsIgnoreCase(type)) {
                    return t;
                }
            }
            return EAU_ET_ELECTRICITE;
        }
    }
}