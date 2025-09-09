package com.dgi.gestionfiscale.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tax_calculation_data", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"tax_payer_no", "tax_type_no", "tax_period_no"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class TaxCalculationData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "calculation_id")
    private Integer calculationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_payer_no", nullable = false)
    private TaxPayer taxPayer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_type_no", nullable = false)
    private TaxType taxType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_period_no", nullable = false)
    private TaxPeriod taxPeriod;

    @Column(name = "calculation_date", nullable = false)
    private LocalDate calculationDate = LocalDate.now();

    // Ces chiffres concernent la taxPeriod liée
    @Column(name = "chiffre_affaire", precision = 19, scale = 2)
    private BigDecimal chiffreAffaire;

    @Column(name = "depenses", precision = 19, scale = 2)
    private BigDecimal depenses;

    @Column(name = "benefice_net", precision = 19, scale = 2)
    private BigDecimal beneficeNet;

    @Column(name = "salaire_mensuel", precision = 19, scale = 2)
    private BigDecimal salaireMensuel;

    // --- Champs d'Audit ---
    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification", nullable = false)
    private LocalDateTime dateModification;
}