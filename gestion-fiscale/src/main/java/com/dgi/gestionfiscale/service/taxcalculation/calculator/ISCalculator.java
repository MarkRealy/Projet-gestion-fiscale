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
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ISCalculator implements ICalculFiscal {
    private final TaxRuleChangeService taxRuleChangeService;
    private final TaxTypeService taxTypeService;

    @Override
    public String getTaxTypeName() {
        return "IS";
    }

    @Override
    public BigDecimal calculateTax(Map<String, BigDecimal> inputData, TaxPeriod taxPeriod) {
        BigDecimal chiffreAffaire = inputData.get("chiffreAffaire");
        if (chiffreAffaire == null) {
            throw new IllegalArgumentException("Le 'chiffreAffaire' est requis pour le calcul de l'IS.");
        }

        // Si CA > 200 000 000 MGA, ce n'est plus de l'IS, c'est de l'IR. L'IS est donc 0.
        // La logique pour appeler l'IRCalculator devra être gérée au niveau du service fiscal global.
        if (chiffreAffaire.compareTo(new BigDecimal("200000000")) > 0) {
            return BigDecimal.ZERO;
        }

        TaxType isTaxType = taxTypeService.getTaxTypeEntityByDescription(getTaxTypeName());

        // Récupérer toutes les règles de tranches IS
        // La convention de nommage est "TrancheIS_SEUIL_MINIMUM"
        List<TaxRuleChange> isRules = taxRuleChangeService.getCurrentEffectiveRulesEntities(
                isTaxType.getTaxTypeNo(), "TrancheIS_%", taxPeriod.getStartDate());

        if (isRules.isEmpty()) {
            throw new TaxRuleChangeNotFoundException("Aucune règle de tranche IS trouvée pour la période " + taxPeriod.getStartDate());
        }

        // Trier les règles par seuil minimum croissant
        isRules.sort((r1, r2) -> {
            try {
                // Extraire le seuil minimum du ruleName (ex: "TrancheIS_20000000" -> 20000000)
                BigDecimal threshold1 = new BigDecimal(r1.getRuleName().split("_")[1]);
                BigDecimal threshold2 = new BigDecimal(r2.getRuleName().split("_")[1]);
                return threshold1.compareTo(threshold2);
            } catch (Exception e) {
                System.err.println("Erreur de format pour le nom de règle IS lors du tri: " + r1.getRuleName() + " ou " + r2.getRuleName());
                return 0;
            }
        });

        BigDecimal calculatedTax = BigDecimal.ZERO;
        BigDecimal previousMaxThreshold = BigDecimal.ZERO; // Seuil maximum de la tranche précédente

        for (int i = 0; i < isRules.size(); i++) {
            TaxRuleChange currentRule = isRules.get(i);
            BigDecimal currentRate = currentRule.getRuleValue();
            BigDecimal currentMinThreshold = new BigDecimal(currentRule.getRuleName().split("_")[1]);

            // Déterminer le seuil maximum de la tranche actuelle
            BigDecimal currentMaxThreshold;
            if (i + 1 < isRules.size()) {
                // Le seuil max est le seuil min de la tranche suivante
                currentMaxThreshold = new BigDecimal(isRules.get(i + 1).getRuleName().split("_")[1]);
            } else {
                // Pour la dernière tranche, le seuil max est 200 000 000 MGA
                currentMaxThreshold = new BigDecimal("200000000");
            }

            // Si le CA est inférieur au seuil minimum de cette tranche, on passe
            if (chiffreAffaire.compareTo(currentMinThreshold) < 0) {
                continue;
            }

            // Calcul de la portion taxable dans cette tranche
            BigDecimal taxablePortionInThisSlice;
            if (chiffreAffaire.compareTo(currentMaxThreshold) <= 0) {
                // Le chiffre d'affaires est dans cette tranche ou est son seuil max
                taxablePortionInThisSlice = chiffreAffaire.subtract(currentMinThreshold);
                calculatedTax = calculatedTax.add(taxablePortionInThisSlice.multiply(currentRate));
                break; // Le calcul est terminé
            } else {
                // Le chiffre d'affaires dépasse cette tranche, taxer la tranche entière
                taxablePortionInThisSlice = currentMaxThreshold.subtract(currentMinThreshold);
                calculatedTax = calculatedTax.add(taxablePortionInThisSlice.multiply(currentRate));
                // previousMaxThreshold n'est pas utilisé directement pour le calcul progressif ici
            }
        }

        return calculatedTax.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean isSubject(Map<String, BigDecimal> inputData, TaxPeriod taxPeriod) {
        BigDecimal chiffreAffaire = inputData.get("chiffreAffaire");
        if (chiffreAffaire == null) return false;

        // Si CA > 200 000 000 MGA, l'entreprise n'est pas assujettie à l'IS (mais à l'IR)
        if (chiffreAffaire.compareTo(new BigDecimal("200000000")) > 0) {
            return false;
        }

        // L'assujettissement à l'IS pour CA <= 200M est si le CA est > 0.
        // Si un seuil minimum d'assujettissement (par ex. pour les micro-entreprises)
        // devait être appliqué, il faudrait le récupérer depuis la DB.
        return chiffreAffaire.compareTo(BigDecimal.ZERO) > 0;
    }
}