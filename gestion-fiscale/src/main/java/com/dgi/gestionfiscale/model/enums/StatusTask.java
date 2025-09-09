package com.dgi.gestionfiscale.model.enums;

/**
 * Représente les différents statuts possibles pour une tâche administrative (AdminTask).
 */
public enum StatusTask {
    EN_COURS("En cours"),   // La tâche est actuellement en cours d'exécution.
    TERMINE("Terminé"),     // La tâche a été achevée par l'administrateur.
    VERIFIE("Vérifié"),    // La tâche terminée a été vérifiée (potentiellement par un superadmin).
    ANNULE("Annulé"),      // La tâche terminée a été annulée.
    ERREUR("Erreur"),      // La tâche terminée est une erreur.
    EN_ATTENTE("En attente");

    private final String description;

    StatusTask(String description) {
        this.description = description;
    }

    /**
     * @return La description lisible du statut de la tâche.
     */
    public String getDescription() {
        return description;
    }

    // toString() retourne par défaut le nom de la constante (ex: "EN_COURS")
    // qui sera stocké en base de données via EnumType.STRING.
}