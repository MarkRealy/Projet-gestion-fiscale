package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.Payment;
import com.dgi.gestionfiscale.model.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    List<Payment> findByAssessment(Assessment assessment);
    List<Payment> findByAssessment_AssessNo(Integer assessmentNo);

    List<Payment> findByPaymentDate(LocalDate paymentDate);
    List<Payment> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate);

    List<Payment> findByUser_UserId(Integer userId);
    List<Payment> findByUser_Username(String username);

    boolean existsByPaymentType_PaymentTypeNo(Integer paymentTypeNo);
    boolean existsByUser_UserId(Integer userId);
    boolean existsByAssessment_AssessNo(Long assessNo);
}