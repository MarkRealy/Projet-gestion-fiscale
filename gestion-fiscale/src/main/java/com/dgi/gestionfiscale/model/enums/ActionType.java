package com.dgi.gestionfiscale.model.enums;

/**
 * Représente le type d'action qui fait l'objet d'une approbation ou d'une validation.
 */
public enum ActionType {
    APPROBATION("Approbation"), // Approbation d'un payment
    VALIDATION("Validation"),   // Validation d'un payment
    CREATION("Création"),
    SUPPRESSION("Suppression"),
    MODIFICATION("Modification");

    private final String description;

    ActionType(String description) {
        this.description = description;
    }

    /**
     * @return La description lisible du type d'action.
     */
    public String getDescription() {
        return description;
    }
}