package com.dgi.gestionfiscale.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "calc_status")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalcStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "calc_status_no")
    private Integer calcStatusNo;

    @Column(name = "calc_status_desc", unique = true, nullable = false, length = 50)
    private String calcStatusDesc;
}