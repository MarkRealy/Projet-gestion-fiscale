package com.dgi.gestionfiscale.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.dgi.gestionfiscale.model.enums.PaymentStatus;
import com.dgi.gestionfiscale.model.enums.DeclarationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "assessment", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"tax_payer_no", "tax_period_no"}) // Un avis d'imposition par contribuable et par période
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "assess_no")
    private Integer assessNo;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_payer_no", nullable = false)
    private TaxPayer taxPayer;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_period_no", nullable = false)
    private TaxPeriod taxPeriod;

    @NotNull
    @Column(name = "total_amount_to_pay", nullable = false, precision = 16, scale = 2)
    private BigDecimal totalAmountToPay;

    // Statut de la déclaration (cycle de vie de l'avis d'imposition)
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "declaration_status", nullable = false, length = 25)
    private DeclarationStatus declarationStatus = DeclarationStatus.BROUILLON;

    // Statut du paiement (pour savoir si l'avis a été payé, partiellement, etc.)
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 25)
    private PaymentStatus paymentStatus = PaymentStatus.NON_PAYE;

    @Column(name = "payment_date") // Date du dernier paiement effectif
    private LocalDate paymentDate;

    @NotNull
    @Column(name = "payment_due_date", nullable = false)
    private LocalDate paymentDueDate;

    // Date de création de l'avis (date métier), pas de la ligne DB
    @NotNull
    @Column(name = "assessment_date", nullable = false, updatable = false)
    private LocalDate assessmentDate;

    // Relation OneToMany vers les détails de chaque taxe dans cet avis
    @OneToMany(mappedBy = "assessment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TaxAssessmentDetail> taxAssessmentDetails;

    // --- Champs d'Audit ---
    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification", nullable = false)
    private LocalDateTime dateModification;
}