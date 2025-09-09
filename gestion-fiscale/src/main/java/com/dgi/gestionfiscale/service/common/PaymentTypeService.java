package com.dgi.gestionfiscale.service.common;

import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeCreateDTO;
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeResponseDTO;
import com.dgi.gestionfiscale.dto.paymenttype.PaymentTypeUpdateDTO;
import com.dgi.gestionfiscale.model.PaymentType;

import java.util.List;

public interface PaymentTypeService {
    PaymentTypeResponseDTO createPaymentType(PaymentTypeCreateDTO dto);
    PaymentTypeResponseDTO getPaymentTypeById(Integer id);
    PaymentType getPaymentTypeEntityById(Integer id);
    PaymentTypeResponseDTO getPaymentTypeByDescription(String description);
    List<PaymentTypeResponseDTO> getAllPaymentTypes();
    PaymentTypeResponseDTO updatePaymentType(Integer id, PaymentTypeUpdateDTO dto);
    void deletePaymentType(Integer id);
}