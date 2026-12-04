package io.github.jossegonnza.pase.costing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PreparationTest {

    private final Ingredient sunflowerOil = new Ingredient("Sunflower oil", BaseUnit.ML,
            new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.50"), new BigDecimal("100"));
    private final Ingredient egg = new Ingredient("Egg", BaseUnit.UNIT,
            new BigDecimal("30"), new BigDecimal("1"), new BigDecimal("6.90"), new BigDecimal("100"));

    @Test
    void costPerBaseUnitDividesLinesCostByYield() {
        Preparation mayonnaise = new Preparation("Mayonnaise", BaseUnit.G, new BigDecimal("250"));
        mayonnaise.addLine(sunflowerOil, new BigDecimal("200"));
        mayonnaise.addLine(egg, new BigDecimal("2"));

        assertThat(mayonnaise.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.00384"));
    }
}
