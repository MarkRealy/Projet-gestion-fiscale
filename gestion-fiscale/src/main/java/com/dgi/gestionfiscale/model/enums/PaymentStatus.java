package com.dgi.gestionfiscale.model.enums;

/**
 * Représente les différents statuts de paiement d'un avis d'imposition (Assessment).
 */
public enum PaymentStatus {
    NON_PAYE("Non payé"),             // L'avis n'a pas encore été payé.
    PAYE_PARTIELLEMENT("Payé partiellement"), // Un paiement partiel a été effectué.
    PAYE("Payé"),                     // L'avis a été entièrement payé.
    ANNULE("Annulé"),                 // L'avis d'imposition a été annulé.
    ERREUR_PAIEMENT("Erreur Paiement"); // Un problème est survenu lors du traitement d'un paiement.

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    /**
     * @return La description lisible du statut de paiement.
     */
    public String getDescription() {
        return description;
    }
}