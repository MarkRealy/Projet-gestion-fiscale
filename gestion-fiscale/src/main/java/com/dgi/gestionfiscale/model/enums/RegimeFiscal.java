package com.dgi.gestionfiscale.model.enums;

/**
 * Représente le régime fiscal principal applicable (souvent basé sur le CA N-1).
 */
public enum RegimeFiscal {
    IR_TVA("Impôt sur le Revenu + TVA"), // Régime du réel (CA >= seuil)
    IS("Impôt Synthétique");           // Régime synthétique (CA < seuil)

    private final String description;

    RegimeFiscal(String description) {
        this.description = description;
    }

    /**
     * @return La description lisible du régime fiscal.
     */
    public String getDescription() {
        return description;
    }
}