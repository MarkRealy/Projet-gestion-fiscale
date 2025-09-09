package com.dgi.gestionfiscale.model;

import com.dgi.gestionfiscale.model.enums.PaymentScheduleType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "tax_type")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaxType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tax_type_no")
    private Integer taxTypeNo;

    @Column(name = "tax_type_desc", nullable = false, unique = true, length = 100)
    private String taxTypeDesc; // IS, IR, TVA, IRSA

    @Column(name = "payment_deadline_days")
    private Integer paymentDeadlineDays;

    @Enumerated(EnumType.STRING) // Stocke le nom de l'enum (ex: "MENSUEL") dans la base de données
    @Column(name = "payment_schedule_type")
    private PaymentScheduleType paymentScheduleType;

    @Column(name = "fixed_deadline_month")
    private Integer fixedDeadlineMonth;

    @Column(name = "fixed_deadline_day_start")
    private Integer fixedDeadlineDayStart;

    @Column(name = "fixed_deadline_day_end")
    private Integer fixedDeadlineDayEnd;
}