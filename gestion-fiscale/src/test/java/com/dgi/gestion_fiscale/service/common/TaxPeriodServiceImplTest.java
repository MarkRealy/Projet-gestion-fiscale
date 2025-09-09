package com.dgi.gestionfiscale.service.common;

import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodCreateDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodResponseDTO;
import com.dgi.gestionfiscale.dto.taxperiod.TaxPeriodUpdateDTO;
import com.dgi.gestionfiscale.exception.alreadyexist.TaxPeriodAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxPeriodInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxPeriodNotFoundException;
import com.dgi.gestionfiscale.exception.overlap.TaxPeriodOverlapException;
import com.dgi.gestionfiscale.mapper.TaxPeriodMapper;
import com.dgi.gestionfiscale.model.TaxPeriod;
import com.dgi.gestionfiscale.repository.AssessmentRepository;
import com.dgi.gestionfiscale.repository.TaxCalculationDataRepository;
import com.dgi.gestionfiscale.repository.TaxPeriodRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaxPeriodServiceImplTest {

    @Mock
    private TaxPeriodRepository taxPeriodRepository;
    @Mock
    private AssessmentRepository assessmentRepository;
    @Mock
    private TaxCalculationDataRepository taxCalculationDataRepository;
    @Mock
    private TaxPeriodMapper taxPeriodMapper;

    @InjectMocks
    private TaxPeriodServiceImpl taxPeriodService;

    private TaxPeriod testTaxPeriod;
    private TaxPeriodCreateDTO testCreateDTO;
    private TaxPeriodResponseDTO testResponseDTO;

    @BeforeEach
    void setUp() {
        testTaxPeriod = new TaxPeriod();
        testTaxPeriod.setTaxPeriodNo(1);
        testTaxPeriod.setTperYear(2023);
        testTaxPeriod.setStartDate(LocalDate.of(2023, 1, 1));
        testTaxPeriod.setEndDate(LocalDate.of(2023, 12, 31));

        testCreateDTO = new TaxPeriodCreateDTO();
        testCreateDTO.setTperYear(2023);
        testCreateDTO.setStartDate(LocalDate.of(2023, 1, 1));
        testCreateDTO.setEndDate(LocalDate.of(2023, 12, 31));

        testResponseDTO = new TaxPeriodResponseDTO();
        testResponseDTO.setTaxPeriodNo(1);
        testResponseDTO.setTperYear(2023);
        testResponseDTO.setStartDate(LocalDate.of(2023, 1, 1));
        testResponseDTO.setEndDate(LocalDate.of(2023, 12, 31));
    }

    // --- Tests pour createTaxPeriod ---
    @Test
    void createTaxPeriod_Success() {
        when(taxPeriodRepository.findByTperYearAndStartDateAndEndDate(anyInt(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(taxPeriodRepository.findOverlappingPeriods(any(LocalDate.class), any(LocalDate.class), isNull()))
                .thenReturn(Collections.emptyList());
        when(taxPeriodMapper.toTaxPeriod(any(TaxPeriodCreateDTO.class))).thenReturn(testTaxPeriod);
        when(taxPeriodRepository.save(any(TaxPeriod.class))).thenReturn(testTaxPeriod);
        when(taxPeriodMapper.toTaxPeriodResponseDTO(any(TaxPeriod.class))).thenReturn(testResponseDTO);

        TaxPeriodResponseDTO result = taxPeriodService.createTaxPeriod(testCreateDTO);

        assertNotNull(result);
        assertEquals(testResponseDTO.getTaxPeriodNo(), result.getTaxPeriodNo());
        verify(taxPeriodRepository, times(1)).save(any(TaxPeriod.class));
    }

    @Test
    void createTaxPeriod_AlreadyExistsException() {
        when(taxPeriodRepository.findByTperYearAndStartDateAndEndDate(anyInt(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Optional.of(testTaxPeriod));

        assertThrows(TaxPeriodAlreadyExistsException.class, () ->
                taxPeriodService.createTaxPeriod(testCreateDTO));
        verify(taxPeriodRepository, never()).save(any(TaxPeriod.class));
    }

    @Test
    void createTaxPeriod_OverlapException() {
        TaxPeriod overlappingPeriod = new TaxPeriod();
        overlappingPeriod.setTaxPeriodNo(2);
        overlappingPeriod.setTperYear(2023);
        overlappingPeriod.setStartDate(LocalDate.of(2023, 6, 1)); // Overlaps
        overlappingPeriod.setEndDate(LocalDate.of(2024, 1, 1));

        when(taxPeriodRepository.findByTperYearAndStartDateAndEndDate(anyInt(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(taxPeriodRepository.findOverlappingPeriods(any(LocalDate.class), any(LocalDate.class), isNull()))
                .thenReturn(Arrays.asList(overlappingPeriod));

        assertThrows(TaxPeriodOverlapException.class, () ->
                taxPeriodService.createTaxPeriod(testCreateDTO));
        verify(taxPeriodRepository, never()).save(any(TaxPeriod.class));
    }

    @Test
    void createTaxPeriod_IllegalArgumentException_StartDateAfterEndDate() {
        testCreateDTO.setStartDate(LocalDate.of(2023, 12, 31));
        testCreateDTO.setEndDate(LocalDate.of(2023, 1, 1));

        assertThrows(IllegalArgumentException.class, () ->
                taxPeriodService.createTaxPeriod(testCreateDTO));
        verify(taxPeriodRepository, never()).save(any(TaxPeriod.class));
    }

    @Test
    void createTaxPeriod_IllegalArgumentException_YearMismatch() {
        testCreateDTO.setTperYear(2022); // Year mismatch
        testCreateDTO.setStartDate(LocalDate.of(2023, 1, 1));
        testCreateDTO.setEndDate(LocalDate.of(2023, 12, 31));

        assertThrows(IllegalArgumentException.class, () ->
                taxPeriodService.createTaxPeriod(testCreateDTO));
        verify(taxPeriodRepository, never()).save(any(TaxPeriod.class));
    }

    // --- Tests pour getCurrentTaxPeriod ---
    @Test
    void getCurrentTaxPeriod_Success() {
        when(taxPeriodRepository.findCurrentTaxPeriod(any(LocalDate.class))).thenReturn(Optional.of(testTaxPeriod));

        TaxPeriod result = taxPeriodService.getCurrentTaxPeriod();

        assertNotNull(result);
        assertEquals(testTaxPeriod.getTaxPeriodNo(), result.getTaxPeriodNo());
        verify(taxPeriodRepository, times(1)).findCurrentTaxPeriod(any(LocalDate.class));
    }

    @Test
    void getCurrentTaxPeriod_NotFound() {
        when(taxPeriodRepository.findCurrentTaxPeriod(any(LocalDate.class))).thenReturn(Optional.empty());

        assertThrows(TaxPeriodNotFoundException.class, () ->
                taxPeriodService.getCurrentTaxPeriod());
    }

    // --- Tests pour updateTaxPeriod ---
    @Test
    void updateTaxPeriod_Success() {
        TaxPeriodUpdateDTO updateDTO = new TaxPeriodUpdateDTO();
        updateDTO.setTperYear(2024);
        updateDTO.setStartDate(LocalDate.of(2024, 1, 1));
        updateDTO.setEndDate(LocalDate.of(2024, 12, 31));

        TaxPeriod updatedPeriod = new TaxPeriod();
        updatedPeriod.setTaxPeriodNo(1);
        updatedPeriod.setTperYear(2024);
        updatedPeriod.setStartDate(LocalDate.of(2024, 1, 1));
        updatedPeriod.setEndDate(LocalDate.of(2024, 12, 31));

        TaxPeriodResponseDTO updatedResponseDTO = new TaxPeriodResponseDTO();
        updatedResponseDTO.setTaxPeriodNo(1);
        updatedResponseDTO.setTperYear(2024);
        updatedResponseDTO.setStartDate(LocalDate.of(2024, 1, 1));
        updatedResponseDTO.setEndDate(LocalDate.of(2024, 12, 31));


        when(taxPeriodRepository.findById(anyInt())).thenReturn(Optional.of(testTaxPeriod)); // Existing period
        when(taxPeriodRepository.findOverlappingPeriods(any(LocalDate.class), any(LocalDate.class), eq(1)))
                .thenReturn(Collections.emptyList());
        when(taxPeriodRepository.save(any(TaxPeriod.class))).thenReturn(updatedPeriod);
        when(taxPeriodMapper.toTaxPeriodResponseDTO(any(TaxPeriod.class))).thenReturn(updatedResponseDTO);

        TaxPeriodResponseDTO result = taxPeriodService.updateTaxPeriod(1, updateDTO);

        assertNotNull(result);
        assertEquals(updatedResponseDTO.getTperYear(), result.getTperYear());
        assertEquals(updatedResponseDTO.getStartDate(), result.getStartDate());
        verify(taxPeriodRepository, times(1)).save(testTaxPeriod); // Verify that the existingTaxPeriod object was saved
    }

    @Test
    void updateTaxPeriod_NotFound() {
        TaxPeriodUpdateDTO updateDTO = new TaxPeriodUpdateDTO();
        when(taxPeriodRepository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(TaxPeriodNotFoundException.class, () ->
                taxPeriodService.updateTaxPeriod(99, updateDTO));
        verify(taxPeriodRepository, never()).save(any(TaxPeriod.class));
    }

    @Test
    void updateTaxPeriod_OverlapException() {
        TaxPeriodUpdateDTO updateDTO = new TaxPeriodUpdateDTO();
        updateDTO.setTperYear(2023);
        updateDTO.setStartDate(LocalDate.of(2023, 6, 1));
        updateDTO.setEndDate(LocalDate.of(2023, 12, 31));

        TaxPeriod existingPeriodToOverlap = new TaxPeriod();
        existingPeriodToOverlap.setTaxPeriodNo(2);
        existingPeriodToOverlap.setTperYear(2023);
        existingPeriodToOverlap.setStartDate(LocalDate.of(2023, 1, 1));
        existingPeriodToOverlap.setEndDate(LocalDate.of(2023, 7, 1));

        when(taxPeriodRepository.findById(anyInt())).thenReturn(Optional.of(testTaxPeriod));
        when(taxPeriodRepository.findOverlappingPeriods(any(LocalDate.class), any(LocalDate.class), eq(1)))
                .thenReturn(Arrays.asList(existingPeriodToOverlap));

        assertThrows(TaxPeriodOverlapException.class, () ->
                taxPeriodService.updateTaxPeriod(1, updateDTO));
        verify(taxPeriodRepository, never()).save(any(TaxPeriod.class));
    }


    // --- Tests pour deleteTaxPeriod ---
    @Test
    void deleteTaxPeriod_Success() {
        when(taxPeriodRepository.existsById(anyInt())).thenReturn(true);
        when(assessmentRepository.existsByTaxPeriod_TaxPeriodNo(anyInt())).thenReturn(false);
        when(taxCalculationDataRepository.existsByTaxPeriod_TaxPeriodNo(anyInt())).thenReturn(false);
        doNothing().when(taxPeriodRepository).deleteById(anyInt());

        taxPeriodService.deleteTaxPeriod(1);

        verify(taxPeriodRepository, times(1)).deleteById(1);
    }

    @Test
    void deleteTaxPeriod_NotFound() {
        when(taxPeriodRepository.existsById(anyInt())).thenReturn(false);

        assertThrows(TaxPeriodNotFoundException.class, () ->
                taxPeriodService.deleteTaxPeriod(99));
        verify(taxPeriodRepository, never()).deleteById(anyInt());
    }

    @Test
    void deleteTaxPeriod_InUseByAssessment() {
        when(taxPeriodRepository.existsById(anyInt())).thenReturn(true);
        when(assessmentRepository.existsByTaxPeriod_TaxPeriodNo(anyInt())).thenReturn(true);

        assertThrows(TaxPeriodInUseException.class, () ->
                taxPeriodService.deleteTaxPeriod(1));
        verify(taxPeriodRepository, never()).deleteById(anyInt());
    }

    @Test
    void deleteTaxPeriod_InUseByTaxCalculationData() {
        when(taxPeriodRepository.existsById(anyInt())).thenReturn(true);
        when(assessmentRepository.existsByTaxPeriod_TaxPeriodNo(anyInt())).thenReturn(false);
        when(taxCalculationDataRepository.existsByTaxPeriod_TaxPeriodNo(anyInt())).thenReturn(true);

        assertThrows(TaxPeriodInUseException.class, () ->
                taxPeriodService.deleteTaxPeriod(1));
        verify(taxPeriodRepository, never()).deleteById(anyInt());
    }

    @Test
    void deleteTaxPeriod_DataIntegrityViolation() {
        when(taxPeriodRepository.existsById(anyInt())).thenReturn(true);
        when(assessmentRepository.existsByTaxPeriod_TaxPeriodNo(anyInt())).thenReturn(false);
        when(taxCalculationDataRepository.existsByTaxPeriod_TaxPeriodNo(anyInt())).thenReturn(false);
        doThrow(DataIntegrityViolationException.class).when(taxPeriodRepository).deleteById(anyInt());

        assertThrows(TaxPeriodInUseException.class, () -> // Custom exception for integrity violation
                taxPeriodService.deleteTaxPeriod(1));
    }
}