package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.util.List;

public record IngredientSummary(Long id, String name, String emoji, BaseUnit baseUnit, String purchaseFormat,
                                BigDecimal packCount, BigDecimal packSize, BigDecimal purchasePrice,
                                BigDecimal yieldPercent, BigDecimal costPerBaseUnit, List<Allergen> allergens) {

    static IngredientSummary from(Ingredient ingredient) {
        return new IngredientSummary(ingredient.getId(), ingredient.getName(), ingredient.getEmoji().orElse(null),
                ingredient.getBaseUnit(), ingredient.getPurchaseFormat().orElse(null), ingredient.getPackCount(),
                ingredient.getPackSize(), ingredient.getPurchasePrice(), ingredient.getYieldPercent(),
                ingredient.costPerBaseUnit(), ingredient.allergens().stream().sorted().toList());
    }
}
