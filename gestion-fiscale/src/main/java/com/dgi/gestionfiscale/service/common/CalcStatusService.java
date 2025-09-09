package com.dgi.gestionfiscale.service.common;

import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusCreateDTO;
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusResponseDTO;
import com.dgi.gestionfiscale.dto.calcstatus.CalcStatusUpdateDTO;

import com.dgi.gestionfiscale.model.CalcStatus;

import java.util.List;

public interface CalcStatusService {
    CalcStatusResponseDTO createCalcStatus(CalcStatusCreateDTO dto);
    CalcStatusResponseDTO getCalcStatusById(Integer id);
    CalcStatus getCalcStatusEntityById(Integer id);
    CalcStatusResponseDTO getCalcStatusByDescription(String description);
    CalcStatus getCalcStatusEntityByDescription(String id);
    List<CalcStatusResponseDTO> getAllCalcStatuses();
    CalcStatusResponseDTO updateCalcStatus(Integer id, CalcStatusUpdateDTO dto);
    void deleteCalcStatus(Integer id);
}