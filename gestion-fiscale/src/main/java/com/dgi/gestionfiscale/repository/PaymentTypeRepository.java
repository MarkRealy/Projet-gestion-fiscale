package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.PaymentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentTypeRepository extends JpaRepository<PaymentType, Integer> {
    /**
     * Recherche un type de paiement par sa description, insensible à la casse.
     *
     * @param paymentTypeDesc La description du type de paiement à rechercher.
     * return Un Optional contenant le type de paiement trouvé, ou un Optional vide si aucun n'est trouvé.
     */
    Optional<PaymentType> findByPaymentTypeDescIgnoreCase(String paymentTypeDesc);
}