package io.github.jossegonnza.pase.costing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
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
}
