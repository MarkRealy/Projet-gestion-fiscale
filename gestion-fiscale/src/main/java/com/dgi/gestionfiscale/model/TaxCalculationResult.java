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

@Entity
@Table(name = "tax_calculation_result")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class TaxCalculationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "result_id")
    private Integer resultId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "calculation_data_id", nullable = false, unique = true)
    private TaxCalculationData taxCalculationData;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_payer_no", nullable = false)
    private TaxPayer taxPayer;

    @Column(name = "calculation_datetime", nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime calculationDatetime;

    @Column(name = "taxable_base", precision = 16, scale = 2)
    private BigDecimal taxableBase;

    @Column(name = "applied_rate", precision = 10, scale = 4)
    private BigDecimal appliedRate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applied_rate_rule_id")
    private TaxRuleChange appliedRateRule;

    @Column(name = "calculated_tax_amount", nullable = false, precision = 16, scale = 2)
    private BigDecimal calculatedTaxAmount;

    @Column(name = "adjustments", nullable = false, precision = 16, scale = 2)
    private BigDecimal adjustments = BigDecimal.ZERO;

    @Column(name = "final_tax_amount", nullable = false, precision = 16, scale = 2)
    private BigDecimal finalTaxAmount;

    // Champ pour stocker les détails de calcul structurés (ex: tranches) au format JSON
    //@Lob
    @Column(name = "calculation_details", columnDefinition = "jsonb")
    private String calculationDetails;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "calc_status_no")
    private CalcStatus calcStatus;

    // --- Champs d'Audit ---
    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification", nullable = false)
    private LocalDateTime dateModification;
}