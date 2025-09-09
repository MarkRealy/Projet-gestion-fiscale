package com.dgi.gestionfiscale.service.taxcalculation.calculator;

import com.dgi.gestionfiscale.model.TaxPeriod;
import java.math.BigDecimal;
import java.util.Map;

/**
 * Interface générique pour un calculateur fiscal.
 * Permet d'encapsuler la logique de calcul spécifique à un impôt.
 */
public interface ICalculFiscal {
    /**
     * Retourne le nom du type de taxe que ce calculateur gère.
     * @return Le nom de la taxe (ex: "IR", "IS", "TVA").
     */
    String getTaxTypeName();

    /**
     * Effectue le calcul de l'impôt.
     * @param inputData Données d'entrée nécessaires pour le calcul (ex: "chiffreAffaire", "beneficeNet", "salaireMensuel").
     * @param taxPeriod La période fiscale concernée par le calcul, pour déterminer les règles applicables.
     * @return Le montant de l'impôt calculé.
     */
    BigDecimal calculateTax(Map<String, BigDecimal> inputData, TaxPeriod taxPeriod);

    /**
     * Détermine si le contribuable est assujetti à cette taxe.
     * @param inputData Données d'entrée pour la détermination de l'assujettissement (ex: "chiffreAffaire").
     * @param taxPeriod La période fiscale concernée par l'assujettissement, pour déterminer les règles applicables.
     * @return true si assujetti, false sinon.
     */
    boolean isSubject(Map<String, BigDecimal> inputData, TaxPeriod taxPeriod);
}