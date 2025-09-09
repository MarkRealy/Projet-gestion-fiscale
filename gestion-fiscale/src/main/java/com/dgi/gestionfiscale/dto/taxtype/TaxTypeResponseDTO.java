package com.dgi.gestionfiscale.dto.taxtype;

import com.dgi.gestionfiscale.model.enums.PaymentScheduleType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaxTypeResponseDTO {
    private Integer taxTypeNo;
    private String taxTypeDesc;
    private Integer paymentDeadlineDays;
    private PaymentScheduleType paymentScheduleType; // Exposer l'enum
    private Integer fixedDeadlineMonth;
    private Integer fixedDeadlineDayStart;
    private Integer fixedDeadlineDayEnd;
}