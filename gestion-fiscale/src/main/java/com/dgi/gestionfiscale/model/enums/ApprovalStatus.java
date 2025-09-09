package com.dgi.gestionfiscale.model.enums;

/**
 * Représente les différents statuts possibles pour une demande d'approbation/validation.
*/
public enum ApprovalStatus {
    EN_ATTENTE("En attente"), // La demande a été soumise mais pas encore traitée.
    APPROUVE("Approuvé"),     // La demande a été approuvée.
    REJETE("Rejeté");         // La demande a été rejetée.

    private final String description;

    ApprovalStatus(String description) {
        this.description = description;
    }

    /**
     * @return La description lisible du statut.
     */
    public String getDescription() {
        return description;
    }

    // toString() retourne par défaut le nom de la constante (ex: "EN_ATTENTE")
    // qui sera stocké en base de données via EnumType.STRING.
}