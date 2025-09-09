package com.dgi.gestionfiscale.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "tax_assessment_detail", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"assessment_id", "tax_type_no"}) // Un type de taxe par Assessment
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class TaxAssessmentDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "assessment_detail_id")
    private Integer assessmentDetailId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment; // Lien vers l'Assessment parent

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_type_no", nullable = false)
    private TaxType taxType; // Le type de taxe concerné par ce détail (IRSA, IS, TVA, etc.)

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_id", unique = true, nullable = false)
    private TaxCalculationResult taxCalculationResult; // Lien vers le résultat de calcul détaillé

    @Column(name = "calculated_amount", nullable = false, precision = 16, scale = 2)
    private BigDecimal calculatedAmount; // Montant de cette taxe individuelle

    // Les champs ci-dessous sont des copies des informations de TaxCalculationResult
    // pour faciliter la lecture sans joindre TaxCalculationResult pour chaque ligne
    @Column(name = "taxable_base", precision = 16, scale = 2)
    private BigDecimal taxableBase;

    @Column(name = "applied_rate", precision = 10, scale = 4)
    private BigDecimal appliedRate;

    @Column(name = "calculation_details_json")
    @JdbcTypeCode(SqlTypes.JSON) // Indique à Hibernate que ce champ est de type JSON
    private String calculationDetailsJson; // Détails de calcul JSON

    // --- Champs d'Audit ---
    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification", nullable = false)
    private LocalDateTime dateModification;
}