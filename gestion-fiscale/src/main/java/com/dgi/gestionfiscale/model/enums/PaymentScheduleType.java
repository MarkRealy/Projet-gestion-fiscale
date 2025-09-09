package com.dgi.gestionfiscale.model.enums;

/**
 * Définit les différents types d'échéanciers de paiement pour les impôts.
 */
public enum PaymentScheduleType {
    MENSUEL("Mensuel", "Paiement effectué chaque mois."),
    TRIMESTRIEL("Trimestriel", "Paiement effectué chaque trimestre."),
    SEMESTRIEL("Semestriel", "Paiement effectué chaque semestre."),
    ANNUEL("Annuel", "Paiement effectué une fois par an."),
    UNIQUE("Unique", "Paiement effectué une seule fois pour une occasion spécifique."),
    PONCTUEL("Ponctuel", "Paiement effectué de manière ponctuelle ou à la demande, sans échéancier fixe."),
    DECALE("Decale", "Paiement effectué lors d'un exercice décalé."),
    FIXE("Fixe", "Paiement avec une date d'échéance fixe."),
    AUTRE("Autre", "Autre type d'échéancier non listé.");

    private final String libelle;
    private final String description;

    PaymentScheduleType(String libelle, String description) {
        this.libelle = libelle;
        this.description = description;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return this.libelle; // Pour un affichage par défaut plus lisible
    }

    /**
     * Permet de retrouver un PaymentScheduleType à partir de son libellé.
     * @param libelle Le libellé à rechercher.
     * @return Le PaymentScheduleType correspondant, ou null si non trouvé.
     */
    public static PaymentScheduleType fromLibelle(String libelle) {
        for (PaymentScheduleType type : PaymentScheduleType.values()) {
            if (type.libelle.equalsIgnoreCase(libelle)) {
                return type;
            }
        }
        return null; // Ou lancer une exception si un libellé invalide n'est pas acceptable
    }
}