package io.github.jossegonnza.pase.costing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class IngredientTest {

    @Test
    void costPerBaseUnitDividesPriceByTotalPackSize() {
        Ingredient tomato = new Ingredient("Crushed tomato", BaseUnit.G,
                new BigDecimal("6"), new BigDecimal("500"), new BigDecimal("9.60"), new BigDecimal("100"));

        assertThat(tomato.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.0032"));
    }

    @Test
    void costPerBaseUnitOnlyCountsTheUsableYield() {
        Ingredient salmon = new Ingredient("Whole salmon", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("4000"), new BigDecimal("48.00"), new BigDecimal("75"));

        assertThat(salmon.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.016"));
    }

    @Test
    void costPerBaseUnitHandlesNonTerminatingDivisions() {
        Ingredient hake = new Ingredient("Whole hake", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("10.00"), new BigDecimal("70"));

        assertThat(hake.costPerBaseUnit()).isCloseTo(new BigDecimal("0.0142857"), within(new BigDecimal("0.0000001")));
    }

    @Test
    void freeIngredientsCostNothing() {
        Ingredient salt = new Ingredient("Salt", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("1000"), BigDecimal.ZERO, new BigDecimal("100"));

        assertThat(salt.costPerBaseUnit()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void allergensAreTheOnesItContains() {
        Ingredient mayonnaiseJar = ingredient("1", "1000", "6.00", "100");
        mayonnaiseJar.addAllergen(Allergen.EGGS);
        mayonnaiseJar.addAllergen(Allergen.MUSTARD);

        assertThat(mayonnaiseJar.allergens()).containsExactlyInAnyOrder(Allergen.EGGS, Allergen.MUSTARD);
    }

    @Test
    void allergensCannotBeChangedFromOutside() {
        Ingredient flour = ingredient("1", "1000", "1.20", "100");
        flour.addAllergen(Allergen.GLUTEN);

        assertThatThrownBy(() -> flour.allergens().remove(Allergen.GLUTEN))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "100.01"})
    void rejectsYieldOutsideZeroToHundred(String yieldPercent) {
        assertThatThrownBy(() -> ingredient("1", "1000", "10.00", yieldPercent))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void rejectsNonPositivePackCount(String packCount) {
        assertThatThrownBy(() -> ingredient(packCount, "1000", "10.00", "100"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-250"})
    void rejectsNonPositivePackSize(String packSize) {
        assertThatThrownBy(() -> ingredient("1", packSize, "10.00", "100"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNegativePurchasePrice() {
        assertThatThrownBy(() -> ingredient("1", "1000", "-0.01", "100"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void changingThePurchasePriceChangesTheCost() {
        Ingredient oil = ingredient("1", "1000", "2.50", "100");

        oil.changePurchasePrice(new BigDecimal("4.00"));

        assertThat(oil.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.004"));
    }

    @Test
    void rejectsChangingToANegativePurchasePrice() {
        Ingredient oil = ingredient("1", "1000", "2.50", "100");

        assertThatThrownBy(() -> oil.changePurchasePrice(new BigDecimal("-1.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Ingredient ingredient(String packCount, String packSize, String purchasePrice, String yieldPercent) {
        return new Ingredient("Test ingredient", BaseUnit.G, new BigDecimal(packCount), new BigDecimal(packSize),
                new BigDecimal(purchasePrice), new BigDecimal(yieldPercent));
    }

    @Test
    void canShowAnEmojiToTellItApartInALongList() {
        Ingredient onion = new Ingredient("Red onion", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.00"), new BigDecimal("80"));

        onion.chooseEmoji("🧅");

        assertThat(onion.getEmoji()).contains("🧅");
    }

    @ParameterizedTest
    @ValueSource(strings = {"🍔", "🫘", "onion", ""})
    void onlyAcceptsEmojisFromTheClosedList(String emoji) {
        Ingredient onion = new Ingredient("Red onion", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.00"), new BigDecimal("80"));

        assertThatThrownBy(() -> onion.chooseEmoji(emoji))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void canGoBackToNoEmoji() {
        Ingredient onion = new Ingredient("Red onion", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.00"), new BigDecimal("80"));
        onion.chooseEmoji("🧅");

        onion.removeEmoji();

        assertThat(onion.getEmoji()).isEmpty();
    }

    @Test
    void changingThePackAndTheYieldChangesTheCost() {
        Ingredient salmon = new Ingredient("Whole salmon", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("4000"), new BigDecimal("48.00"), new BigDecimal("75"));

        salmon.changePack(new BigDecimal("2"), new BigDecimal("3000"));
        salmon.changeYield(new BigDecimal("80"));

        assertThat(salmon.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.01"));
    }

    @Test
    void rejectsChangingToAnEmptyPackOrAnImpossibleYield() {
        Ingredient salmon = new Ingredient("Whole salmon", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("4000"), new BigDecimal("48.00"), new BigDecimal("75"));

        assertThatThrownBy(() -> salmon.changePack(BigDecimal.ZERO, new BigDecimal("3000")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> salmon.changeYield(new BigDecimal("101")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(salmon.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.016"));
    }

    @Test
    void replacesItsAllergensWhenTheSupplierChangesTheRecipe() {
        Ingredient chorizo = new Ingredient("Chorizo", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("12.00"), new BigDecimal("100"));
        chorizo.addAllergen(Allergen.MILK);
        chorizo.addAllergen(Allergen.SULPHITES);

        chorizo.replaceAllergens(Set.of(Allergen.SULPHITES, Allergen.SOYBEANS));

        assertThat(chorizo.allergens()).containsExactlyInAnyOrder(Allergen.SULPHITES, Allergen.SOYBEANS);
    }
}
