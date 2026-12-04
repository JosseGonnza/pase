package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.util.List;

public record PreparationView(Long id, String name, BaseUnit baseUnit, BigDecimal yieldQuantity, String method,
                              BigDecimal costPerBaseUnit, List<Allergen> allergens, List<PreparationLineView> lines) {

    static PreparationView from(Preparation preparation) {
        return new PreparationView(preparation.getId(), preparation.getName(), preparation.getBaseUnit(),
                preparation.getYieldQuantity(), preparation.getMethod().orElse(null), preparation.costPerBaseUnit(),
                preparation.allergens().stream().sorted().toList(),
                preparation.getLines().stream().map(PreparationLineView::from).toList());
    }
}
