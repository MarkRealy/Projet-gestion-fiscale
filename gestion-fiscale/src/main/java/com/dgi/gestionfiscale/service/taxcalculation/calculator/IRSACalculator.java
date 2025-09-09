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
public class IRSACalculator implements ICalculFiscal {

    private final TaxRuleChangeService taxRuleChangeService;
    private final TaxTypeService taxTypeService;

    @Override
    public String getTaxTypeName() {
        return "IRSA";
    }

    @Override
    public BigDecimal calculateTax(Map<String, BigDecimal> inputData, TaxPeriod taxPeriod) {
        BigDecimal salaireMensuel = inputData.get("salaireMensuel");
        if (salaireMensuel == null) {
            throw new IllegalArgumentException("Le 'salaireMensuel' est requis pour le calcul de l'IRSA.");
        }

        TaxType irsaTaxType = taxTypeService.getTaxTypeEntityByDescription(getTaxTypeName());

        // Récupérer les règles de tranches IRSA (ex: "IRSA_TRANCHE_350000_SEUIL_MAX", "IRSA_TRANCHE_400000_SEUIL_MAX", ...)
        List<TaxRuleChange> irsaTrancheRules = taxRuleChangeService.getCurrentEffectiveRulesEntities(
                irsaTaxType.getTaxTypeNo(), "IRSA_TRANCHE_%_SEUIL_MAX", taxPeriod.getStartDate());

        if (irsaTrancheRules.isEmpty()) {
            throw new TaxRuleChangeNotFoundException("Aucune règle de tranche IRSA trouvée pour la période " + taxPeriod.getStartDate());
        }

        // Trier les règles par seuil maximum croissant
        irsaTrancheRules.sort((r1, r2) -> {
            try {
                // Extraire le seuil max du ruleName (ex: "IRSA_TRANCHE_350000_SEUIL_MAX" -> 350000)
                BigDecimal seuil1 = new BigDecimal(r1.getRuleName().split("_")[2]);
                BigDecimal seuil2 = new BigDecimal(r2.getRuleName().split("_")[2]);
                return seuil1.compareTo(seuil2);
            } catch (Exception e) {
                System.err.println("Erreur lors de l'extraction du seuil max pour trier les tranches IRSA: " + r1.getRuleName() + " ou " + r2.getRuleName());
                return 0;
            }
        });

        BigDecimal irsaTax = BigDecimal.ZERO;
        BigDecimal remainingSalary = salaireMensuel;
        BigDecimal previousThreshold = BigDecimal.ZERO; // Seuil minimum de la tranche actuelle

        // Appliquer les tranches
        for (TaxRuleChange rule : irsaTrancheRules) {
            BigDecimal currentMaxThreshold = new BigDecimal(rule.getRuleName().split("_")[2]);
            BigDecimal currentRate = rule.getRuleValue();

            if (remainingSalary.compareTo(previousThreshold) > 0) { // S'il reste du salaire à taxer
                BigDecimal taxablePortionInThisSlice;

                if (remainingSalary.compareTo(currentMaxThreshold) <= 0) {
                    // Le salaire restant est entièrement dans cette tranche (ou y est inclus)
                    taxablePortionInThisSlice = remainingSalary.subtract(previousThreshold);
                    irsaTax = irsaTax.add(taxablePortionInThisSlice.multiply(currentRate));
                    remainingSalary = BigDecimal.ZERO; // Plus rien à taxer
                    break; // Fin du calcul
                } else {
                    // Le salaire restant dépasse cette tranche, taxer la portion de cette tranche
                    taxablePortionInThisSlice = currentMaxThreshold.subtract(previousThreshold);
                    irsaTax = irsaTax.add(taxablePortionInThisSlice.multiply(currentRate));
                    previousThreshold = currentMaxThreshold; // Le seuil maximum actuel devient le seuil minimum de la prochaine
                    remainingSalary = remainingSalary.subtract(taxablePortionInThisSlice);
                }
            }
        }

        // Gérer la dernière tranche "au-delà de 600 000 MGA"
        if (remainingSalary.compareTo(BigDecimal.ZERO) > 0) {
            List<TaxRuleChange> maxRateRule = taxRuleChangeService.getCurrentEffectiveRulesEntities(
                    irsaTaxType.getTaxTypeNo(), "IRSA_TAUX_AU_DELA", taxPeriod.getStartDate());
            if (!maxRateRule.isEmpty() && maxRateRule.get(0).getRuleValue() != null) {
                irsaTax = irsaTax.add(remainingSalary.multiply(maxRateRule.get(0).getRuleValue()));
            } else {
                throw new TaxRuleChangeNotFoundException("Règle 'IRSA_TAUX_AU_DELA' non trouvée pour la dernière tranche.");
            }
        }

        return irsaTax.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean isSubject(Map<String, BigDecimal> inputData, TaxPeriod taxPeriod) {
        // L'assujettissement est souvent basé sur un salaire minimum ou simplement si le salaire est non nul.
        // Selon la table, 0-350k est à 0%, ce qui implique qu'on est "assujetti" mais l'impôt est nul.
        // Si vous avez un seuil d'assujettissement distinct, utilisez-le.
        BigDecimal salaireMensuel = inputData.get("salaireMensuel");
        return salaireMensuel != null && salaireMensuel.compareTo(BigDecimal.ZERO) > 0;
    }
}