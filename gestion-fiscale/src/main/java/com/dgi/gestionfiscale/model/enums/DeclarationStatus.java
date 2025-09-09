package com.dgi.gestionfiscale.model.enums;

public enum DeclarationStatus {
    BROUILLON,   // Draft: l'avis est créé mais n'est pas encore finalisé
    SOUMIS,      // Submitted: le contribuable a soumis sa déclaration
    VALIDE,      // Validated/Approved: L'administration a validé la déclaration
    ANNULE       // Cancelled: La déclaration a été annulée
}