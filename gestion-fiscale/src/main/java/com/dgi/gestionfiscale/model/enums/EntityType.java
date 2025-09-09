package com.dgi.gestionfiscale.model.enums;

/**
 * Représente le type d'entité légale d'un contribuable.
 */
public enum EntityType {
    COMPANY("Société/Entreprise"), // Personne morale
    INDIVIDUAL("Individuel/Personne Physique"); // Personne physique (inclut indépendants, salariés...)

    private final String description;

    EntityType(String description) {
        this.description = description;
    }

    /**
     * @return La description lisible du type d'entité.
     */
    public String getDescription() {
        return description;
    }
}