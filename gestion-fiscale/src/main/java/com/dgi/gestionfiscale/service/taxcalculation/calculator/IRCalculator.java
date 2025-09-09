package com.dgi.gestionfiscale.service.taxcalculation.calculator;

import com.dgi.gestionfiscale.exception.notfound.TaxRuleChangeNotFoundException;
import com.dgi.gestionfiscale.model.TaxPeriod;
import com.dgi.gestionfiscale.model.TaxRuleChange;
import com.dgi.gestionfiscale.model.TaxType;
import com.dgi.gestionfiscale.service.taxrulechange.TaxRuleChangeService;
import com.dgi.gestionfiscale.service.common.TaxTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class IRCalculator implements ICalculFiscal {
    private final TaxRuleChangeService taxRuleChangeService;
    private final TaxTypeService taxTypeService;

    @Override
    public String getTaxTypeName() {
        return "IR";
    }

    @Override
    public BigDecimal calculateTax(Map<String, BigDecimal> inputData, TaxPeriod taxPeriod) {
        BigDecimal revenuAnnuelNet = inputData.get("revenuAnnuelNet");
        if (revenuAnnuelNet == null) {
            throw new IllegalArgumentException("Le 'revenuAnnuelNet' est requis pour le calcul de l'IR.");
        }

        TaxType irTaxType = taxTypeService.getTaxTypeEntityByDescription(getTaxTypeName());

        List<TaxRuleChange> irRates = taxRuleChangeService.getCurrentEffectiveRulesEntities(
                irTaxType.getTaxTypeNo(), "TauxIR", taxPeriod.getStartDate());

        if (irRates.isEmpty() || irRates.get(0).getRuleValue() == null) {
            throw new TaxRuleChangeNotFoundException("Règle 'TauxIR' non trouvée ou valeur nulle pour la période " + taxPeriod.getStartDate());
        }
        BigDecimal irRate = irRates.get(0).getRuleValue();

        BigDecimal calculatedTax = revenuAnnuelNet.multiply(irRate);
        return calculatedTax.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean isSubject(Map<String, BigDecimal> inputData, TaxPeriod taxPeriod) {
        BigDecimal chiffreAffaire = inputData.get("chiffreAffaire");
        if (chiffreAffaire == null) return false;

        TaxType irTaxType = taxTypeService.getTaxTypeEntityByDescription(getTaxTypeName());

        // Récupération du seuil d'assujettissement IR
        List<TaxRuleChange> irSubjectThresholds = taxRuleChangeService.getCurrentEffectiveRulesEntities(
                irTaxType.getTaxTypeNo(), "SeuilAssujettissementIR", taxPeriod.getStartDate());

        if (irSubjectThresholds.isEmpty() || irSubjectThresholds.get(0).getRuleValue() == null) {
            throw new TaxRuleChangeNotFoundException("Règle 'SeuilAssujettissementIR' non trouvée ou valeur nulle pour la période " + taxPeriod.getStartDate());
        }
        BigDecimal threshold = irSubjectThresholds.get(0).getRuleValue();

        return chiffreAffaire.compareTo(threshold) > 0;
    }
}