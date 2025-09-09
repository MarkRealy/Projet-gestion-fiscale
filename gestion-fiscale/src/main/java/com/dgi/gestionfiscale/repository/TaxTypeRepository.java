package com.dgi.gestionfiscale.repository;

import com.dgi.gestionfiscale.model.TaxType;
import com.dgi.gestionfiscale.model.enums.PaymentScheduleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaxTypeRepository extends JpaRepository<TaxType, Integer> {
    /**
     * Recherche un type d'impôt par sa description, insensible à la casse (utile pour éviter doublons/erreurs de saisie).
     *
     * @param taxTypeDesc La description du type d'impôt à rechercher.
     * @return Un Optional contenant le type d'impôt trouvé, ou un Optional vide si aucun n'est trouvé.
     */
    Optional<TaxType> findByTaxTypeDescIgnoreCase(String taxTypeDesc);

    /**
     * Recherche les types d'impôt ayant un délai de paiement spécifique en jours.
     *
     * @param paymentDeadlineDays Le délai de paiement en jours à rechercher.
     * @return Une liste des types d'impôt ayant le délai de paiement spécifié.
     */
    List<TaxType> findByPaymentDeadlineDays(Integer paymentDeadlineDays);

    List<TaxType> findByPaymentScheduleType(PaymentScheduleType paymentScheduleType);
}