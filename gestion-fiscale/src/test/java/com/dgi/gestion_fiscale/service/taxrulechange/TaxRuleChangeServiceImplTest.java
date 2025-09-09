package com.dgi.gestionfiscale.service.taxrulechange;

import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeCreateDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeResponseDTO;
import com.dgi.gestionfiscale.dto.taxrulechange.TaxRuleChangeUpdateDTO;
import com.dgi.gestionfiscale.dto.taxtype.TaxTypeResponseDTO;
import com.dgi.gestionfiscale.exception.alreadyexist.TaxRuleChangeAlreadyExistsException;
import com.dgi.gestionfiscale.exception.inuse.TaxRuleChangeInUseException;
import com.dgi.gestionfiscale.exception.notfound.TaxRuleChangeNotFoundException;
import com.dgi.gestionfiscale.exception.overlap.TaxRuleChangeOverlapException;
import com.dgi.gestionfiscale.mapper.TaxRuleChangeMapper;
import com.dgi.gestionfiscale.model.TaxRuleChange;
import com.dgi.gestionfiscale.model.TaxType;
import com.dgi.gestionfiscale.repository.TaxCalculationResultRepository;
import com.dgi.gestionfiscale.repository.TaxRuleChangeRepository;
import com.dgi.gestionfiscale.service.common.TaxTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaxRuleChangeServiceImplTest {

    @Mock
    private TaxRuleChangeRepository taxRuleChangeRepository;
    @Mock
    private TaxTypeService taxTypeService;
    @Mock
    private TaxCalculationResultRepository taxCalculationResultRepository;
    @Mock
    private TaxRuleChangeMapper taxRuleChangeMapper;

    @InjectMocks
    private TaxRuleChangeServiceImpl taxRuleChangeService;

    private TaxType testTaxType;
    private TaxRuleChange testRuleChange;
    private TaxRuleChangeCreateDTO testCreateDTO;
    private TaxRuleChangeResponseDTO testResponseDTO;

    @BeforeEach
    void setUp() {
        // Initialisation d'un TaxType pour les tests
        testTaxType = new TaxType();
        testTaxType.setTaxTypeNo(1);
        testTaxType.setTaxTypeDesc("IR");

        // Créez une instance de TaxTypeResponseDTO pour l'utiliser dans TaxRuleChangeResponseDTO
        TaxTypeResponseDTO testTaxTypeResponseDTO = new TaxTypeResponseDTO();
        testTaxTypeResponseDTO.setTaxTypeNo(testTaxType.getTaxTypeNo());
        testTaxTypeResponseDTO.setTaxTypeDesc(testTaxType.getTaxTypeDesc());

        // Initialisation d'une TaxRuleChange
        testRuleChange = new TaxRuleChange();
        testRuleChange.setRuleId(1);
        testRuleChange.setTaxType(testTaxType);
        testRuleChange.setRuleName("TAUX_STANDARD");
        testRuleChange.setRuleValue(new BigDecimal("0.15"));
        testRuleChange.setEffectiveDate(LocalDate.of(2023, 1, 1));
        testRuleChange.setEndDate(LocalDate.of(2023, 12, 31));

        // Initialisation d'un DTO de création
        testCreateDTO = new TaxRuleChangeCreateDTO();
        testCreateDTO.setTaxTypeId(testTaxType.getTaxTypeNo());
        testCreateDTO.setRuleName("TAUX_STANDARD");
        testCreateDTO.setRuleValue(new BigDecimal("0.15"));
        testCreateDTO.setEffectiveDate(LocalDate.of(2023, 1, 1));
        testCreateDTO.setEndDate(LocalDate.of(2023, 12, 31));

        // Initialisation d'un DTO de réponse
        testResponseDTO = new TaxRuleChangeResponseDTO();
        testResponseDTO.setRuleId(1);
        testResponseDTO.setTaxType(testTaxTypeResponseDTO);
        testResponseDTO.setRuleName("TAUX_STANDARD");
        testResponseDTO.setRuleValue(new BigDecimal("0.15"));
        testResponseDTO.setEffectiveDate(LocalDate.of(2023, 1, 1));
        testResponseDTO.setEndDate(LocalDate.of(2023, 12, 31));
    }

    // --- Tests pour createTaxRuleChange ---
    @Test
    void createTaxRuleChange_Success() {
        // Mocking
        when(taxTypeService.getTaxTypeEntityById(anyInt())).thenReturn(testTaxType);
        when(taxRuleChangeRepository.findByTaxType_TaxTypeNoAndRuleNameAndEffectiveDate(anyInt(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty()); // Pas de règle existante
        when(taxRuleChangeRepository.findAllByTaxTypeAndRuleNameExcludingId(anyInt(), anyString(), any())).thenReturn(Collections.emptyList()); // Pas de chevauchement
        when(taxRuleChangeMapper.toTaxRuleChange(any(TaxRuleChangeCreateDTO.class))).thenReturn(testRuleChange);
        when(taxRuleChangeRepository.save(any(TaxRuleChange.class))).thenReturn(testRuleChange);
        when(taxRuleChangeMapper.toTaxRuleChangeResponseDTO(any(TaxRuleChange.class))).thenReturn(testResponseDTO);

        // Exécution
        TaxRuleChangeResponseDTO result = taxRuleChangeService.createTaxRuleChange(testCreateDTO);

        // Assertions
        assertNotNull(result);
        assertEquals(testResponseDTO.getRuleId(), result.getRuleId());
        assertEquals(testResponseDTO.getRuleName(), result.getRuleName());
        verify(taxRuleChangeRepository, times(1)).save(any(TaxRuleChange.class));
    }

    @Test
    void createTaxRuleChange_AlreadyExistsException() {
        // Mocking
        when(taxTypeService.getTaxTypeEntityById(anyInt())).thenReturn(testTaxType);
        when(taxRuleChangeRepository.findByTaxType_TaxTypeNoAndRuleNameAndEffectiveDate(anyInt(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.of(testRuleChange)); // Règle existante trouvée

        // Exécution et Assertion
        assertThrows(TaxRuleChangeAlreadyExistsException.class, () ->
                taxRuleChangeService.createTaxRuleChange(testCreateDTO));
        verify(taxRuleChangeRepository, never()).save(any(TaxRuleChange.class)); // S'assurer que save n'est pas appelé
    }

    @Test
    void createTaxRuleChange_OverlapException() {
        // Créer une règle existante qui chevauche
        TaxRuleChange overlappingRule = new TaxRuleChange();
        overlappingRule.setRuleId(2);
        overlappingRule.setTaxType(testTaxType);
        overlappingRule.setRuleName("TAUX_STANDARD");
        overlappingRule.setEffectiveDate(LocalDate.of(2023, 1, 15)); // Chevauche
        overlappingRule.setEndDate(LocalDate.of(2024, 1, 15));

        // Mocking
        when(taxTypeService.getTaxTypeEntityById(anyInt())).thenReturn(testTaxType);
        when(taxRuleChangeRepository.findByTaxType_TaxTypeNoAndRuleNameAndEffectiveDate(anyInt(), anyString(), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(taxRuleChangeRepository.findAllByTaxTypeAndRuleNameExcludingId(anyInt(), anyString(), isNull())) // excludeId est null pour la création
                .thenReturn(Arrays.asList(overlappingRule));

        // Exécution et Assertion
        assertThrows(TaxRuleChangeOverlapException.class, () ->
                taxRuleChangeService.createTaxRuleChange(testCreateDTO));
        verify(taxRuleChangeRepository, never()).save(any(TaxRuleChange.class));
    }

    @Test
    void createTaxRuleChange_IllegalArgumentException_EndDateBeforeEffectiveDate() {
        // Modifier le DTO pour un cas invalide
        testCreateDTO.setEndDate(LocalDate.of(2022, 12, 31)); // EndDate avant EffectiveDate

        // Exécution et Assertion
        assertThrows(IllegalArgumentException.class, () ->
                taxRuleChangeService.createTaxRuleChange(testCreateDTO));
        verify(taxRuleChangeRepository, never()).save(any(TaxRuleChange.class));
    }

    // --- Tests pour getTaxRuleChangeById ---
    @Test
    void getTaxRuleChangeById_Success() {
        // Mocking
        when(taxRuleChangeRepository.findById(anyInt())).thenReturn(Optional.of(testRuleChange));
        when(taxRuleChangeMapper.toTaxRuleChangeResponseDTO(any(TaxRuleChange.class))).thenReturn(testResponseDTO);

        // Exécution
        TaxRuleChangeResponseDTO result = taxRuleChangeService.getTaxRuleChangeById(1);

        // Assertions
        assertNotNull(result);
        assertEquals(testResponseDTO.getRuleId(), result.getRuleId());
    }

    @Test
    void getTaxRuleChangeById_NotFound() {
        // Mocking
        when(taxRuleChangeRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Exécution et Assertion
        assertThrows(TaxRuleChangeNotFoundException.class, () ->
                taxRuleChangeService.getTaxRuleChangeById(99));
    }

    // --- Tests pour getTaxRuleChangeEntityById (déjà existante, juste pour s'assurer) ---
    @Test
    void getTaxRuleChangeEntityById_Success() {
        when(taxRuleChangeRepository.findById(anyInt())).thenReturn(Optional.of(testRuleChange));
        TaxRuleChange result = taxRuleChangeService.getTaxRuleChangeEntityById(1);
        assertNotNull(result);
        assertEquals(testRuleChange.getRuleId(), result.getRuleId());
    }

    @Test
    void getTaxRuleChangeEntityById_NotFound() {
        when(taxRuleChangeRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(TaxRuleChangeNotFoundException.class, () ->
                taxRuleChangeService.getTaxRuleChangeEntityById(99));
    }


    // --- Tests pour les nouvelles méthodes qui retournent des entités ---

    @Test
    void getCurrentEffectiveRulesEntities_Success() {
        // Mocking
        when(taxTypeService.getTaxTypeEntityById(anyInt())).thenReturn(testTaxType);
        when(taxRuleChangeRepository.findCurrentEffectiveRules(anyInt(), anyString(), any(LocalDate.class)))
                .thenReturn(Arrays.asList(testRuleChange));

        // Exécution
        List<TaxRuleChange> result = taxRuleChangeService.getCurrentEffectiveRulesEntities(
                testTaxType.getTaxTypeNo(), testRuleChange.getRuleName(), LocalDate.now());

        // Assertions
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testRuleChange.getRuleId(), result.get(0).getRuleId());
        verify(taxRuleChangeRepository, times(1)).findCurrentEffectiveRules(anyInt(), anyString(), any(LocalDate.class));
    }

    @Test
    void getHistoryByTaxTypeAndRuleEntities_Success() {
        // Mocking
        when(taxTypeService.getTaxTypeEntityById(anyInt())).thenReturn(testTaxType);
        when(taxRuleChangeRepository.findHistoryByTaxTypeAndRule(anyInt(), anyString()))
                .thenReturn(Arrays.asList(testRuleChange));

        // Exécution
        List<TaxRuleChange> result = taxRuleChangeService.getHistoryByTaxTypeAndRuleEntities(
                testTaxType.getTaxTypeNo(), testRuleChange.getRuleName());

        // Assertions
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testRuleChange.getRuleId(), result.get(0).getRuleId());
        verify(taxRuleChangeRepository, times(1)).findHistoryByTaxTypeAndRule(anyInt(), anyString());
    }

    @Test
    void getRulesHistoryUpToDateEntities_Success() {
        // Mocking
        when(taxTypeService.getTaxTypeEntityById(anyInt())).thenReturn(testTaxType);
        when(taxRuleChangeRepository.getRulesHistoryUpToDate(anyInt(), anyString(), any(LocalDate.class)))
                .thenReturn(Arrays.asList(testRuleChange));

        // Exécution
        List<TaxRuleChange> result = taxRuleChangeService.getRulesHistoryUpToDateEntities(
                testTaxType.getTaxTypeNo(), testRuleChange.getRuleName(), LocalDate.now());

        // Assertions
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testRuleChange.getRuleId(), result.get(0).getRuleId());
        verify(taxRuleChangeRepository, times(1)).getRulesHistoryUpToDate(anyInt(), anyString(), any(LocalDate.class));
    }

    @Test
    void getRulesEffectiveDuringYearEntities_Success() {
        // Mocking
        when(taxTypeService.getTaxTypeEntityById(anyInt())).thenReturn(testTaxType);
        when(taxRuleChangeRepository.findRulesEffectiveDuringYear(anyInt(), anyString(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(testRuleChange));

        // Exécution
        List<TaxRuleChange> result = taxRuleChangeService.getRulesEffectiveDuringYearEntities(
                testTaxType.getTaxTypeNo(), testRuleChange.getRuleName(), LocalDate.of(2023, 1, 1), LocalDate.of(2023, 12, 31));

        // Assertions
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testRuleChange.getRuleId(), result.get(0).getRuleId());
        verify(taxRuleChangeRepository, times(1)).findRulesEffectiveDuringYear(anyInt(), anyString(), any(LocalDate.class), any(LocalDate.class));
    }


    // --- Tests pour updateTaxRuleChange ---
    @Test
    void updateTaxRuleChange_Success() {
        TaxRuleChangeUpdateDTO updateDTO = new TaxRuleChangeUpdateDTO();
        updateDTO.setRuleValue(new BigDecimal("0.20"));
        updateDTO.setEndDate(LocalDate.of(2024, 12, 31));

        TaxTypeResponseDTO updatedTaxTypeResponseDTO = new TaxTypeResponseDTO();
        updatedTaxTypeResponseDTO.setTaxTypeNo(testTaxType.getTaxTypeNo());
        updatedTaxTypeResponseDTO.setTaxTypeDesc(testTaxType.getTaxTypeDesc());

        TaxRuleChange updatedRule = new TaxRuleChange();
        updatedRule.setRuleId(1);
        updatedRule.setTaxType(testTaxType);
        updatedRule.setRuleName("TAUX_STANDARD");
        updatedRule.setRuleValue(new BigDecimal("0.20")); // Updated value
        updatedRule.setEffectiveDate(LocalDate.of(2023, 1, 1));
        updatedRule.setEndDate(LocalDate.of(2024, 12, 31)); // Updated end date

        TaxRuleChangeResponseDTO updatedResponseDTO = new TaxRuleChangeResponseDTO();
        updatedResponseDTO.setRuleId(1);
        updatedResponseDTO.setTaxType(updatedTaxTypeResponseDTO);
        updatedResponseDTO.setRuleName("TAUX_STANDARD");
        updatedResponseDTO.setRuleValue(new BigDecimal("0.20"));
        updatedResponseDTO.setEffectiveDate(LocalDate.of(2023, 1, 1));
        updatedResponseDTO.setEndDate(LocalDate.of(2024, 12, 31));

        // Mocking
        when(taxRuleChangeRepository.findById(anyInt())).thenReturn(Optional.of(testRuleChange)); // Existing rule
        when(taxRuleChangeRepository.findAllByTaxTypeAndRuleNameExcludingId(anyInt(), anyString(), eq(1)))
                .thenReturn(Collections.emptyList()); // No overlap
        when(taxRuleChangeRepository.save(any(TaxRuleChange.class))).thenReturn(updatedRule);
        when(taxRuleChangeMapper.toTaxRuleChangeResponseDTO(any(TaxRuleChange.class))).thenReturn(updatedResponseDTO);

        // Exécution
        TaxRuleChangeResponseDTO result = taxRuleChangeService.updateTaxRuleChange(1, updateDTO);

        // Assertions
        assertNotNull(result);
        assertEquals(updatedResponseDTO.getRuleValue(), result.getRuleValue());
        assertEquals(updatedResponseDTO.getEndDate(), result.getEndDate());
        verify(taxRuleChangeRepository, times(1)).save(testRuleChange); // Verify that the existingRule object was saved
    }

    @Test
    void updateTaxRuleChange_NotFound() {
        TaxRuleChangeUpdateDTO updateDTO = new TaxRuleChangeUpdateDTO();
        when(taxRuleChangeRepository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(TaxRuleChangeNotFoundException.class, () ->
                taxRuleChangeService.updateTaxRuleChange(99, updateDTO));
        verify(taxRuleChangeRepository, never()).save(any(TaxRuleChange.class));
    }

    @Test
    void updateTaxRuleChange_OverlapException() {
        TaxRuleChangeUpdateDTO updateDTO = new TaxRuleChangeUpdateDTO();
        updateDTO.setEffectiveDate(LocalDate.of(2023, 1, 10)); // Change effective date to create overlap

        TaxRuleChange existingRuleToOverlap = new TaxRuleChange();
        existingRuleToOverlap.setRuleId(2);
        existingRuleToOverlap.setTaxType(testTaxType);
        existingRuleToOverlap.setRuleName("TAUX_STANDARD");
        existingRuleToOverlap.setEffectiveDate(LocalDate.of(2023, 1, 5));
        existingRuleToOverlap.setEndDate(LocalDate.of(2023, 1, 15));


        // Mocking
        when(taxRuleChangeRepository.findById(anyInt())).thenReturn(Optional.of(testRuleChange));
        when(taxRuleChangeRepository.findAllByTaxTypeAndRuleNameExcludingId(anyInt(), anyString(), eq(1)))
                .thenReturn(Arrays.asList(existingRuleToOverlap));

        // Exécution et Assertion
        assertThrows(TaxRuleChangeOverlapException.class, () ->
                taxRuleChangeService.updateTaxRuleChange(1, updateDTO));
        verify(taxRuleChangeRepository, never()).save(any(TaxRuleChange.class));
    }


    // --- Tests pour deleteTaxRuleChange ---
    @Test
    void deleteTaxRuleChange_Success() {
        // Mocking
        when(taxRuleChangeRepository.existsById(anyInt())).thenReturn(true);
        when(taxCalculationResultRepository.existsByAppliedRateRule_RuleId(anyInt())).thenReturn(false);
        doNothing().when(taxRuleChangeRepository).deleteById(anyInt());

        // Exécution
        taxRuleChangeService.deleteTaxRuleChange(1);

        // Assertion
        verify(taxRuleChangeRepository, times(1)).deleteById(1);
    }

    @Test
    void deleteTaxRuleChange_NotFound() {
        // Mocking
        when(taxRuleChangeRepository.existsById(anyInt())).thenReturn(false);

        // Exécution et Assertion
        assertThrows(TaxRuleChangeNotFoundException.class, () ->
                taxRuleChangeService.deleteTaxRuleChange(99));
        verify(taxRuleChangeRepository, never()).deleteById(anyInt());
    }

    @Test
    void deleteTaxRuleChange_InUse() {
        // Mocking
        when(taxRuleChangeRepository.existsById(anyInt())).thenReturn(true);
        when(taxCalculationResultRepository.existsByAppliedRateRule_RuleId(anyInt())).thenReturn(true); // Rule is in use

        // Exécution et Assertion
        assertThrows(TaxRuleChangeInUseException.class, () ->
                taxRuleChangeService.deleteTaxRuleChange(1));
        verify(taxRuleChangeRepository, never()).deleteById(anyInt());
    }

    @Test
    void deleteTaxRuleChange_DataIntegrityViolation() {
        // Mocking
        when(taxRuleChangeRepository.existsById(anyInt())).thenReturn(true);
        when(taxCalculationResultRepository.existsByAppliedRateRule_RuleId(anyInt())).thenReturn(false);
        doThrow(DataIntegrityViolationException.class).when(taxRuleChangeRepository).deleteById(anyInt());

        // Exécution et Assertion
        assertThrows(TaxRuleChangeInUseException.class, () -> // Custom exception for integrity violation
                taxRuleChangeService.deleteTaxRuleChange(1));
    }
}