package com.dgi.gestionfiscale.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "tax_period", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tper_year", "start_date", "end_date"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaxPeriod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tax_period_no")
    private Integer taxPeriodNo;

    @Column(name = "tper_year", nullable = false)
    private Integer tperYear;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
}