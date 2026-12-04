package io.github.jossegonnza.pase.costing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class DishTest {

    private final Ingredient bread = new Ingredient("Sourdough bread", BaseUnit.G,
            new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("5.00"), new BigDecimal("100"));
    private final Ingredient glutenFreeBread = new Ingredient("Gluten-free bread", BaseUnit.G,
            new BigDecimal("1"), new BigDecimal("500"), new BigDecimal("6.00"), new BigDecimal("100"));
    private final Ingredient avocado = new Ingredient("Avocado", BaseUnit.G,
            new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("6.00"), new BigDecimal("60"));
    private final Ingredient egg = new Ingredient("Egg", BaseUnit.UNIT,
            new BigDecimal("30"), new BigDecimal("1"), new BigDecimal("7.50"), new BigDecimal("100"));
    private final Ingredient bacon = new Ingredient("Bacon", BaseUnit.G,
            new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("19.00"), new BigDecimal("100"));
    private final RestaurantSettings settings = new RestaurantSettings(new BigDecimal("10"), new BigDecimal("30"));

    @Test
    void costPerPortionAddsItsLines() {
        assertThat(avocadoToast().costPerPortion()).isEqualByComparingTo(new BigDecimal("2.20"));
    }

    @Test
    void netPriceRemovesVat() {
        assertThat(avocadoToast().netPrice(settings)).isEqualByComparingTo(new BigDecimal("11.00"));
    }

    @Test
    void foodCostIsCostOverNetPrice() {
        assertThat(avocadoToast().foodCostPercent(settings)).isEqualByComparingTo(new BigDecimal("20"));
    }

    @Test
    void marginIsNetPriceMinusCost() {
        assertThat(avocadoToast().margin(settings)).isEqualByComparingTo(new BigDecimal("8.80"));
    }

    @Test
    void isOverTargetWhenFoodCostExceedsTheRestaurantTarget() {
        RestaurantSettings strictRestaurant = new RestaurantSettings(new BigDecimal("10"), new BigDecimal("15"));

        assertThat(avocadoToast().isOverTarget(strictRestaurant)).isTrue();
        assertThat(avocadoToast().isOverTarget(settings)).isFalse();
    }

    @Test
    void isNotOverTargetWhenFoodCostEqualsIt() {
        RestaurantSettings exactRestaurant = new RestaurantSettings(new BigDecimal("10"), new BigDecimal("20"));

        assertThat(avocadoToast().isOverTarget(exactRestaurant)).isFalse();
    }

    @Test
    void ownTargetOverridesTheRestaurantTarget() {
        Dish toast = avocadoToast();
        toast.setTargetFoodCost(new BigDecimal("18"));

        assertThat(toast.isOverTarget(settings)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "100.01"})
    void rejectsOwnTargetOutsideZeroToHundred(String target) {
        Dish toast = avocadoToast();

        assertThatThrownBy(() -> toast.setTargetFoodCost(new BigDecimal(target)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void clearingOwnTargetFallsBackToTheRestaurantTarget() {
        Dish toast = avocadoToast();
        toast.setTargetFoodCost(new BigDecimal("18"));
        toast.setTargetFoodCost(null);

        assertThat(toast.isOverTarget(settings)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-12.10"})
    void rejectsNonPositiveSalePrice(String salePrice) {
        assertThatThrownBy(() -> new Dish("Avocado toast", new BigDecimal(salePrice)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-80"})
    void rejectsNonPositiveLineQuantity(String quantity) {
        Dish toast = avocadoToast();

        assertThatThrownBy(() -> toast.addLine(bread, new BigDecimal(quantity)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ingredientLinesAreRemovableByDefault() {
        DishLine eggLine = new Dish("Fried egg", new BigDecimal("4.00")).addLine(egg, new BigDecimal("1"));

        assertThat(eggLine.isRemovable()).isTrue();
    }

    @Test
    void preparationLinesAreNeverRemovable() {
        Preparation guacamole = new Preparation("Guacamole", BaseUnit.G, new BigDecimal("500"));
        DishLine guacamoleLine = new Dish("Nachos", new BigDecimal("9.50")).addLine(guacamole, new BigDecimal("80"));

        assertThat(guacamoleLine.isRemovable()).isFalse();
    }

    @Test
    void ingredientLinesCanBeMarkedAsFixed() {
        DishLine breadLine = avocadoToast().addLine(bread, new BigDecimal("20"));

        breadLine.setRemovable(false);

        assertThat(breadLine.isRemovable()).isFalse();
    }

    @Test
    void rejectsMakingAPreparationLineRemovable() {
        Preparation guacamole = new Preparation("Guacamole", BaseUnit.G, new BigDecimal("500"));
        DishLine guacamoleLine = new Dish("Nachos", new BigDecimal("9.50")).addLine(guacamole, new BigDecimal("80"));

        assertThatThrownBy(() -> guacamoleLine.setRemovable(true))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void substituteCostUsesTheSameQuantityByDefault() {
        DishLine breadLine = new Dish("Toast", new BigDecimal("3.00")).addLine(bread, new BigDecimal("80"));

        breadLine.setSubstitute(glutenFreeBread, null);

        assertThat(breadLine.substituteCost())
                .hasValueSatisfying(cost -> assertThat(cost).isEqualByComparingTo(new BigDecimal("0.96")));
    }

    @Test
    void substituteCostUsesItsOwnQuantityWhenGiven() {
        DishLine breadLine = new Dish("Toast", new BigDecimal("3.00")).addLine(bread, new BigDecimal("80"));

        breadLine.setSubstitute(glutenFreeBread, new BigDecimal("60"));

        assertThat(breadLine.substituteCost())
                .hasValueSatisfying(cost -> assertThat(cost).isEqualByComparingTo(new BigDecimal("0.72")));
    }

    @Test
    void rejectsTheSameComponentAsSubstitute() {
        DishLine breadLine = new Dish("Toast", new BigDecimal("3.00")).addLine(bread, new BigDecimal("80"));

        assertThatThrownBy(() -> breadLine.setSubstitute(bread, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-60"})
    void rejectsNonPositiveSubstituteQuantity(String substituteQuantity) {
        DishLine breadLine = new Dish("Toast", new BigDecimal("3.00")).addLine(bread, new BigDecimal("80"));

        assertThatThrownBy(() -> breadLine.setSubstitute(glutenFreeBread, new BigDecimal(substituteQuantity)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void lineWithoutSubstituteHasNoSubstituteCost() {
        DishLine breadLine = new Dish("Toast", new BigDecimal("3.00")).addLine(bread, new BigDecimal("80"));

        assertThat(breadLine.substituteCost()).isEmpty();
    }

    @Test
    void lineKnowsTheAllergensOfItsComponentAndOfItsSubstitute() {
        bread.addAllergen(Allergen.GLUTEN);
        glutenFreeBread.addAllergen(Allergen.EGGS);
        DishLine breadLine = new Dish("Toast", new BigDecimal("3.00")).addLine(bread, new BigDecimal("80"));
        breadLine.setSubstitute(glutenFreeBread, null);

        assertThat(breadLine.allergens()).containsExactly(Allergen.GLUTEN);
        assertThat(breadLine.substituteAllergens()).containsExactly(Allergen.EGGS);
    }

    @Test
    void dishAllergensComeFromItsLinesButNotFromSubstitutes() {
        bread.addAllergen(Allergen.GLUTEN);
        egg.addAllergen(Allergen.EGGS);
        glutenFreeBread.addAllergen(Allergen.SOYBEANS);
        Dish toast = avocadoToast();
        toast.addLine(bread, new BigDecimal("10")).setSubstitute(glutenFreeBread, null);

        assertThat(toast.allergens()).containsExactlyInAnyOrder(Allergen.GLUTEN, Allergen.EGGS);
    }

    @Test
    void rejectsPublishingADishWithoutLines() {
        Dish emptyDish = new Dish("Empty plate", new BigDecimal("5.00"));

        assertThatThrownBy(emptyDish::publish)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void publishesAndUnpublishesADishWithLines() {
        Dish toast = avocadoToast();

        toast.publish();
        assertThat(toast.isPublished()).isTrue();

        toast.unpublish();
        assertThat(toast.isPublished()).isFalse();
    }

    @Test
    void knowsWhetherItUsesAComponentDirectlyOrInsideAPreparation() {
        Ingredient oil = new Ingredient("Sunflower oil", BaseUnit.ML,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.50"), new BigDecimal("100"));
        Preparation mayonnaise = new Preparation("Mayonnaise", BaseUnit.G, new BigDecimal("250"));
        mayonnaise.addLine(oil, new BigDecimal("200"));
        Dish toast = avocadoToast();
        toast.addLine(mayonnaise, new BigDecimal("20"));
        toast.getLines().getFirst().setSubstitute(glutenFreeBread, new BigDecimal("60"));

        assertThat(toast.uses(bacon)).isTrue();
        assertThat(toast.uses(mayonnaise)).isTrue();
        assertThat(toast.uses(oil)).isTrue();
        assertThat(toast.uses(glutenFreeBread)).isFalse();
    }

    @Test
    void emptyingAPublishedDishTakesItOffTheMenu() {
        Dish toast = avocadoToast();
        toast.publish();

        toast.clearLines();

        assertThat(toast.getLines()).isEmpty();
        assertThat(toast.isPublished()).isFalse();
    }

    @Test
    void changingTheSalePriceChangesTheFoodCost() {
        Dish toast = avocadoToast();

        toast.rename("Avocado toast");
        toast.describe("Sourdough, smashed avocado, fried egg and crispy bacon.");
        toast.changeSalePrice(new BigDecimal("13.20"));

        assertThat(toast.getName()).isEqualTo("Avocado toast");
        assertThat(toast.getDescription()).contains("Sourdough, smashed avocado, fried egg and crispy bacon.");
        assertThat(toast.foodCostPercent(settings)).isCloseTo(new BigDecimal("18.33"), within(new BigDecimal("0.01")));
    }

    @Test
    void rejectsChangingTheSalePriceToZero() {
        Dish toast = avocadoToast();

        assertThatThrownBy(() -> toast.changeSalePrice(BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(toast.getSalePrice()).isEqualByComparingTo("12.10");
    }

    @Test
    void archivingADishTakesItOffTheMenu() {
        Dish toast = avocadoToast();
        toast.publish();

        toast.archive();

        assertThat(toast.isArchived()).isTrue();
        assertThat(toast.isPublished()).isFalse();
    }

    @Test
    void rejectsASubstituteQuantityWithoutASubstitute() {
        DishLine bread = avocadoToast().getLines().getFirst();

        assertThatThrownBy(() -> bread.setSubstitute(null, new BigDecimal("60")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void replacingTheLinesKeepsAPublishedDishOnTheMenu() {
        Dish toast = avocadoToast();
        toast.publish();

        toast.replaceLines(List.of(
                new DishRecipeLine(bread, new BigDecimal("80"), false, glutenFreeBread, new BigDecimal("60")),
                new DishRecipeLine(avocado, new BigDecimal("60"), null, null, null)));

        assertThat(toast.isPublished()).isTrue();
        assertThat(toast.costPerPortion()).isEqualByComparingTo(new BigDecimal("1.00"));
        assertThat(toast.getLines().getFirst().isRemovable()).isFalse();
        assertThat(toast.getLines().getFirst().substituteCost().orElseThrow()).isEqualByComparingTo("0.72");
        assertThat(toast.getLines().getLast().isRemovable()).isTrue();
    }

    private Dish avocadoToast() {
        Dish toast = new Dish("Avocado toast with egg and bacon", new BigDecimal("12.10"));
        toast.addLine(bread, new BigDecimal("80"));
        toast.addLine(avocado, new BigDecimal("60"));
        toast.addLine(egg, new BigDecimal("1"));
        toast.addLine(bacon, new BigDecimal("50"));
        return toast;
    }
}