package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.util.Set;

public record NewIngredient(String name, String emoji, BaseUnit baseUnit, String purchaseFormat,
                            BigDecimal packCount, BigDecimal packSize, BigDecimal purchasePrice,
                            BigDecimal yieldPercent, Set<Allergen> allergens) {

    Ingredient toIngredient() {
        Ingredient ingredient = new Ingredient(name, baseUnit, packCount == null ? BigDecimal.ONE : packCount,
                packSize, purchasePrice, yieldPercent);
        ingredient.describePurchaseFormat(purchaseFormat);
        if (emoji != null) {
            ingredient.chooseEmoji(emoji);
        }
        if (allergens != null) {
            allergens.forEach(ingredient::addAllergen);
        }
        return ingredient;
    }
}
