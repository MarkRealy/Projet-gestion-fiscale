package com.dgi.gestionfiscale.model;

import com.dgi.gestionfiscale.model.enums.EntityType;
import com.dgi.gestionfiscale.model.enums.RegimeFiscal;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Set;

@Entity
@Table(name = "tax_payer")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaxPayer {
    @Id
    @Column(name = "tax_payer_no")
    private Long taxPayerNo;

    @Column(name = "nif", unique = true, nullable = false, length = 20)
    private String nif;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "registration_date", nullable = false)
    private LocalDate registrationDate;

    @Enumerated(EnumType.STRING) // Mapper l'Enum en String
    @Column(name = "entity_type", nullable = false, length = 20)
    private EntityType entityType = EntityType.COMPANY;

    @Column(name = "est_salarie", nullable = false)
    private boolean estSalarie = false; // Défaut false

    @Enumerated(EnumType.STRING)
    @Column(name = "regime_fiscal", length = 10) // Nullable, car déterminé annuellement
    private RegimeFiscal regimeFiscal;

    @Column(name = "ca_annee_precedente", precision = 16, scale = 2)
    private BigDecimal caAnneePrecedente;

    // Un TaxPayer est associé à UN User (de rôle CONTRIBUABLE)
    // C'est le côté propriétaire de la relation OneToOne
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    // Relations avec les données fiscales (si elles sont possédées par un TaxPayer)
    @OneToMany(mappedBy = "taxPayer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<TaxCalculationData> taxCalculationData;

    @OneToMany(mappedBy = "taxPayer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<TaxCalculationResult> taxCalculationResults;

    @OneToMany(mappedBy = "taxPayer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Assessment> assessments;

    @OneToMany(mappedBy = "taxPayer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Payment> payments;
}