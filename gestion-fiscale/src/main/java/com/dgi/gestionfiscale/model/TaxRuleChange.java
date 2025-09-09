package com.dgi.gestionfiscale.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tax_rule_change", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"tax_type_no", "rule_name", "effective_date"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaxRuleChange {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rule_id")
    private Integer ruleId;

    @ManyToOne
    @JoinColumn(name = "tax_type_no", nullable = false)
    private TaxType taxType;

    @Column(name = "rule_name", nullable = false, length = 50) // ex: IS_Tranche_1000000, IS_Tranche_5000000, IRSA_SEUIL_350000
    private String ruleName;

    @Column(name = "rule_value", nullable = false, precision = 16, scale = 4)
    private BigDecimal ruleValue;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "end_date")
    private LocalDate endDate;
}