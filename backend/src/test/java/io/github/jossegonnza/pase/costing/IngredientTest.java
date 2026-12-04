package io.github.jossegonnza.pase.costing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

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
}
