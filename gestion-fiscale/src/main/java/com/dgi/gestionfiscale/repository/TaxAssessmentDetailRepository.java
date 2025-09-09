package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.TaxAssessmentDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaxAssessmentDetailRepository extends JpaRepository<TaxAssessmentDetail, Long> {
    boolean existsByTaxCalculationResult_ResultId(Integer resultId);
}