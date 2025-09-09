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
public class TVACalculator implements ICalculFiscal {

    private final TaxRuleChangeService taxRuleChangeService;
    private final TaxTypeService taxTypeService;

    @Override
    public String getTaxTypeName() {
        return "TVA";
    }

    @Override
    public BigDecimal calculateTax(Map<String, BigDecimal> inputData, TaxPeriod taxPeriod) {
        BigDecimal chiffreAffaireTaxable = inputData.get("chiffreAffaireTaxable");
        if (chiffreAffaireTaxable == null) {
            throw new IllegalArgumentException("Le 'chiffreAffaireTaxable' est requis pour le calcul de la TVA.");
        }

        TaxType tvaTaxType = taxTypeService.getTaxTypeEntityByDescription(getTaxTypeName());

        // Récupération du taux TVA (par exemple, "TauxTVA")
        List<TaxRuleChange> tvaRates = taxRuleChangeService.getCurrentEffectiveRulesEntities(
                tvaTaxType.getTaxTypeNo(), "TauxTVA", taxPeriod.getStartDate());

        if (tvaRates.isEmpty() || tvaRates.get(0).getRuleValue() == null) {
            throw new TaxRuleChangeNotFoundException("Règle 'TauxTVA' non trouvée ou valeur nulle pour la période " + taxPeriod.getStartDate());
        }
        BigDecimal tvaRate = tvaRates.get(0).getRuleValue();

        BigDecimal calculatedTax = chiffreAffaireTaxable.multiply(tvaRate);
        return calculatedTax.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean isSubject(Map<String, BigDecimal> inputData, TaxPeriod taxPeriod) {
        // L'assujettissement à la TVA n'a pas été précisé par un seuil dans la nouvelle logique.
        // Par défaut, nous considérons qu'un chiffre d'affaires taxable non nul rend assujetti.
        // Si un seuil d'assujettissement existe, il faudra le récupérer ici.
        BigDecimal chiffreAffaireTaxable = inputData.get("chiffreAffaireTaxable");
        return chiffreAffaireTaxable != null && chiffreAffaireTaxable.compareTo(BigDecimal.ZERO) > 0;
    }
}