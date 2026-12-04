package io.github.jossegonnza.pase.costing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreparationTest {

    private final Ingredient sunflowerOil = new Ingredient("Sunflower oil", BaseUnit.ML,
            new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.50"), new BigDecimal("100"));
    private final Ingredient egg = new Ingredient("Egg", BaseUnit.UNIT,
            new BigDecimal("30"), new BigDecimal("1"), new BigDecimal("6.90"), new BigDecimal("100"));
    private final Ingredient mustard = new Ingredient("Dijon mustard", BaseUnit.G,
            new BigDecimal("1"), new BigDecimal("500"), new BigDecimal("3.50"), new BigDecimal("100"));
    private final Ingredient tuna = new Ingredient("Canned tuna", BaseUnit.G,
            new BigDecimal("1"), new BigDecimal("900"), new BigDecimal("9.00"), new BigDecimal("100"));
    private final Ingredient redOnion = new Ingredient("Red onion", BaseUnit.G,
            new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.00"), new BigDecimal("80"));

    @Test
    void costPerBaseUnitDividesLinesCostByYield() {
        Preparation mayonnaise = mayonnaise();

        assertThat(mayonnaise.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.00384"));
    }

    @Test
    void costPerBaseUnitIncludesNestedPreparations() {
        Preparation tunaMix = new Preparation("Tuna mix", BaseUnit.G, new BigDecimal("500"));
        tunaMix.addLine(mayonnaise(), new BigDecimal("100"));
        tunaMix.addLine(tuna, new BigDecimal("350"));
        tunaMix.addLine(redOnion, new BigDecimal("50"));

        assertThat(tunaMix.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.008018"));
    }

    @Test
    void allergensComeFromItsLines() {
        egg.addAllergen(Allergen.EGGS);
        mustard.addAllergen(Allergen.MUSTARD);
        Preparation mayonnaise = mayonnaise();
        mayonnaise.addLine(mustard, new BigDecimal("10"));

        assertThat(mayonnaise.allergens()).containsExactlyInAnyOrder(Allergen.EGGS, Allergen.MUSTARD);
    }

    @Test
    void allergensComeFromNestedPreparations() {
        egg.addAllergen(Allergen.EGGS);
        tuna.addAllergen(Allergen.FISH);
        Preparation tunaMix = new Preparation("Tuna mix", BaseUnit.G, new BigDecimal("500"));
        tunaMix.addLine(mayonnaise(), new BigDecimal("100"));
        tunaMix.addLine(tuna, new BigDecimal("350"));
        tunaMix.addLine(redOnion, new BigDecimal("50"));

        assertThat(tunaMix.allergens()).containsExactlyInAnyOrder(Allergen.EGGS, Allergen.FISH);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void rejectsNonPositiveYield(String yieldQuantity) {
        assertThatThrownBy(() -> new Preparation("Mayonnaise", BaseUnit.G, new BigDecimal(yieldQuantity)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsUnitAsBaseUnit() {
        assertThatThrownBy(() -> new Preparation("Croquettes", BaseUnit.UNIT, new BigDecimal("40")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-10"})
    void rejectsNonPositiveLineQuantity(String quantity) {
        Preparation mayonnaise = mayonnaise();

        assertThatThrownBy(() -> mayonnaise.addLine(sunflowerOil, new BigDecimal(quantity)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void emptyPreparationCostsNothingAndHasNoAllergens() {
        Preparation draft = new Preparation("Draft sauce", BaseUnit.ML, new BigDecimal("500"));

        assertThat(draft.costPerBaseUnit()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(draft.allergens()).isEmpty();
    }

    @Test
    void rejectsContainingItself() {
        Preparation mayonnaise = mayonnaise();

        assertThatThrownBy(() -> mayonnaise.addLine(mayonnaise, new BigDecimal("10")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsContainingAPreparationThatAlreadyContainsIt() {
        Preparation mayonnaise = mayonnaise();
        Preparation tunaMix = new Preparation("Tuna mix", BaseUnit.G, new BigDecimal("500"));
        tunaMix.addLine(mayonnaise, new BigDecimal("100"));

        assertThatThrownBy(() -> mayonnaise.addLine(tunaMix, new BigDecimal("10")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsCyclesAtAnyDepth() {
        Preparation base = new Preparation("Base", BaseUnit.G, new BigDecimal("100"));
        Preparation middle = new Preparation("Middle", BaseUnit.G, new BigDecimal("100"));
        Preparation top = new Preparation("Top", BaseUnit.G, new BigDecimal("100"));
        middle.addLine(base, new BigDecimal("50"));
        top.addLine(middle, new BigDecimal("50"));

        assertThatThrownBy(() -> base.addLine(top, new BigDecimal("10")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private Preparation mayonnaise() {
        Preparation mayonnaise = new Preparation("Mayonnaise", BaseUnit.G, new BigDecimal("250"));
        mayonnaise.addLine(sunflowerOil, new BigDecimal("200"));
        mayonnaise.addLine(egg, new BigDecimal("2"));
        return mayonnaise;
    }

    @Test
    void replacingTheLinesChangesTheRecipe() {
        Ingredient oil = new Ingredient("Sunflower oil", BaseUnit.ML,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.50"), new BigDecimal("100"));
        Ingredient egg = new Ingredient("Egg", BaseUnit.UNIT,
                new BigDecimal("30"), new BigDecimal("1"), new BigDecimal("7.50"), new BigDecimal("100"));
        Ingredient lemon = new Ingredient("Lemon juice", BaseUnit.ML,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("4.00"), new BigDecimal("100"));
        Preparation mayonnaise = new Preparation("Mayonnaise", BaseUnit.G, new BigDecimal("250"));
        mayonnaise.addLine(oil, new BigDecimal("200"));
        mayonnaise.addLine(egg, new BigDecimal("2"));

        mayonnaise.replaceLines(List.of(
                new RecipeLine(egg, new BigDecimal("1")),
                new RecipeLine(oil, new BigDecimal("220")),
                new RecipeLine(lemon, new BigDecimal("5"))));

        assertThat(mayonnaise.getLines()).extracting(PreparationLine::getComponent).containsExactly(egg, oil, lemon);
        assertThat(mayonnaise.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.00328"));
    }

    @Test
    void rejectsTheSameComponentTwiceInOneRecipe() {
        Ingredient oil = new Ingredient("Sunflower oil", BaseUnit.ML,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.50"), new BigDecimal("100"));
        Preparation mayonnaise = new Preparation("Mayonnaise", BaseUnit.G, new BigDecimal("250"));

        assertThatThrownBy(() -> mayonnaise.replaceLines(List.of(
                new RecipeLine(oil, new BigDecimal("200")),
                new RecipeLine(oil, new BigDecimal("20")))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void replacingTheLinesStillRejectsCycles() {
        Preparation mayonnaise = new Preparation("Mayonnaise", BaseUnit.G, new BigDecimal("250"));
        Preparation tunaMix = new Preparation("Tuna mix", BaseUnit.G, new BigDecimal("500"));
        tunaMix.addLine(mayonnaise, new BigDecimal("100"));

        assertThatThrownBy(() -> mayonnaise.replaceLines(List.of(new RecipeLine(tunaMix, new BigDecimal("50")))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void changesItsYieldAndKeepsItsMethod() {
        Ingredient oil = new Ingredient("Sunflower oil", BaseUnit.ML,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.50"), new BigDecimal("100"));
        Preparation mayonnaise = new Preparation("Mayonnaise", BaseUnit.G, new BigDecimal("250"));
        mayonnaise.addLine(oil, new BigDecimal("200"));

        mayonnaise.changeYield(new BigDecimal("200"));
        mayonnaise.describeMethod("Emulsify the oil slowly into the yolks.");

        assertThat(mayonnaise.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.0025"));
        assertThat(mayonnaise.getMethod()).contains("Emulsify the oil slowly into the yolks.");
    }
}
