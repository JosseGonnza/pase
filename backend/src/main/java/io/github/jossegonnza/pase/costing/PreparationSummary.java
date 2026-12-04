package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.util.List;

public record PreparationSummary(Long id, String name, BaseUnit baseUnit, BigDecimal yieldQuantity,
                                 BigDecimal costPerBaseUnit, List<Allergen> allergens) {

    static PreparationSummary from(Preparation preparation) {
        return new PreparationSummary(preparation.getId(), preparation.getName(), preparation.getBaseUnit(),
                preparation.getYieldQuantity(), preparation.costPerBaseUnit(),
                preparation.allergens().stream().sorted().toList());
    }
}
