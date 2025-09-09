package com.dgi.gestionfiscale.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity // Indique que cette classe est une entité JPA et doit être persistée dans la base de données
@Table(name = "role") // Spécifie le nom de la table dans la base de données
@Data // Annotation Lombok qui génère automatiquement les getters, setters, equals, hashCode et toString
@NoArgsConstructor // Annotation Lombok qui génère un constructeur sans argument
@AllArgsConstructor // Annotation Lombok qui génère un constructeur avec tous les arguments
public class Role {
    @Id // Indique que cette propriété est la clé primaire de l'entité
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Spécifie la stratégie de génération de la clé primaire (auto-incrémentée par la base de données)
    @Column(name = "role_id") // Spécifie le nom de la colonne dans la table
    private Integer roleId;

    @Column(name = "role_name", unique = true, nullable = false, length = 50) // Spécifie le nom de la colonne, qu'elle doit être unique et ne peut pas être nulle
    private String roleName;
}