package com.dgi.gestionfiscale.service.common;

import com.dgi.gestionfiscale.dto.taxtype.TaxTypeCreateDTO;
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeResponseDTO;
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeUpdateDTO;
import com.dgi.gestionfiscale.model.TaxType;
import com.dgi.gestionfiscale.model.enums.PaymentScheduleType;

import java.util.List;

public interface TaxTypeService {
    TaxTypeResponseDTO createTaxType(TaxTypeCreateDTO dto);
    TaxTypeResponseDTO getTaxTypeById(Integer id);
    TaxType getTaxTypeEntityById(Integer id);
    TaxTypeResponseDTO getTaxTypeByDescription(String description);
    TaxType getTaxTypeEntityByDescription(String description);
    List<TaxTypeResponseDTO> getAllTaxTypes();
    List<TaxTypeResponseDTO> getTaxTypesByPaymentDeadlineDays(Integer deadlineDays);
    List<TaxTypeResponseDTO> getTaxTypesByPaymentScheduleType(PaymentScheduleType scheduleType);
    TaxTypeResponseDTO updateTaxType(Integer id, TaxTypeUpdateDTO dto);
    void deleteTaxType(Integer id);
}