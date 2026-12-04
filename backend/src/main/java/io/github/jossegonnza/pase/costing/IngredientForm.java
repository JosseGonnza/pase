package io.github.jossegonnza.pase.costing;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

public record IngredientForm(
        @NotBlank @Size(max = 120) String name,
        String emoji,
        @NotNull BaseUnit baseUnit,
        @Size(max = 40) String purchaseFormat,
        @Positive @Digits(integer = 7, fraction = 3) BigDecimal packCount,
        @NotNull @Positive @Digits(integer = 9, fraction = 3) BigDecimal packSize,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal purchasePrice,
        @NotNull @Positive @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal yieldPercent,
        Set<Allergen> allergens) {

    Ingredient toIngredient() {
        Ingredient ingredient = new Ingredient(name.strip(), baseUnit, packCountOrOne(), packSize, purchasePrice,
                yieldPercent);
        describe(ingredient);
        return ingredient;
    }

    void applyTo(Ingredient ingredient) {
        if (baseUnit != ingredient.getBaseUnit()) {
            throw new IllegalArgumentException("The base unit of an ingredient cannot change");
        }
        ingredient.rename(name.strip());
        ingredient.changePack(packCountOrOne(), packSize);
        ingredient.changePurchasePrice(purchasePrice);
        ingredient.changeYield(yieldPercent);
        describe(ingredient);
    }

    private void describe(Ingredient ingredient) {
        ingredient.describePurchaseFormat(purchaseFormat);
        if (emoji == null) {
            ingredient.removeEmoji();
        } else {
            ingredient.chooseEmoji(emoji);
        }
        ingredient.replaceAllergens(allergens == null ? Set.of() : allergens);
    }

    private BigDecimal packCountOrOne() {
        return packCount == null ? BigDecimal.ONE : packCount;
    }
}
