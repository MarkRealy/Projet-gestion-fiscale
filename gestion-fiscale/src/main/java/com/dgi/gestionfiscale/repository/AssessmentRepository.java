package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.Assessment;
import com.dgi.gestionfiscale.model.enums.PaymentStatus;
import com.dgi.gestionfiscale.model.enums.DeclarationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {
    Optional<Assessment> findByTaxPayer_TaxPayerNoAndTaxPeriod_TaxPeriodNo(Long taxPayerNo, Integer taxPeriodNo);

    List<Assessment> findByDeclarationStatus(DeclarationStatus declarationStatus);

    List<Assessment> findByPaymentStatus(PaymentStatus paymentStatus);
    List<Assessment> findByPaymentDate(LocalDate paymentDate);
    List<Assessment> findByPaymentDueDate(LocalDate paymentDueDate);
    List<Assessment> findByPaymentDueDateBetween(LocalDate startDate, LocalDate endDate);
    List<Assessment> findByAssessmentDate(LocalDate assessmentDate);
    List<Assessment> findByAssessmentDateBetween(LocalDate startDate, LocalDate endDate);
    List<Assessment> findByTaxPayer_TaxPayerNo(Long taxPayerNo);
    List<Assessment> findByTaxPeriod_TaxPeriodNo(Integer taxPeriodNo);

    List<Assessment> findByDeclarationStatusAndTaxPayer_TaxPayerNo(DeclarationStatus declarationStatus, Long taxPayerNo);
    List<Assessment> findByPaymentStatusAndTaxPayer_TaxPayerNo(PaymentStatus paymentStatus, Long taxPayerNo);
    List<Assessment> findByPaymentDateAndTaxPayer_TaxPayerNo(LocalDate paymentDate, Long taxPayerNo);
    List<Assessment> findByPaymentDueDateAndTaxPayer_TaxPayerNo(LocalDate paymentDueDate, Long taxPayerNo);
    List<Assessment> findByPaymentDueDateBetweenAndTaxPayer_TaxPayerNo(LocalDate startDate, LocalDate endDate, Long taxPayerNo);
    List<Assessment> findByAssessmentDateAndTaxPayer_TaxPayerNo(LocalDate assessmentDate, Long taxPayerNo);
    List<Assessment> findByAssessmentDateBetweenAndTaxPayer_TaxPayerNo(LocalDate startDate, LocalDate endDate, Long taxPayerNo);
    List<Assessment> findByTaxPeriod_TaxPeriodNoAndTaxPayer_TaxPayerNo(Integer taxPeriodNo, Long taxPayerNo);
    List<Assessment> findByTaxAssessmentDetails_TaxType_TaxTypeNoAndTaxPayer_TaxPayerNo(Integer taxTypeNo, Long taxPayerNo);
    Optional<Assessment> findByTaxAssessmentDetails_TaxCalculationResult_ResultIdAndTaxPayer_TaxPayerNo(Integer resultId, Long taxPayerNo);

    // Méthodes pour rechercher via les détails (un JOIN implicite)
    List<Assessment> findByTaxAssessmentDetails_TaxType_TaxTypeNo(Integer taxTypeNo);
    Optional<Assessment> findByTaxAssessmentDetails_TaxCalculationResult_ResultId(Integer resultId);

    boolean existsByTaxPeriod_TaxPeriodNo(Integer taxPeriodNo);
    boolean existsByTaxPayer_TaxPayerNo(Long taxPayerNo);
}