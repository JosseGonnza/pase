package io.github.jossegonnza.pase.costing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class IngredientTest {

    @Test
    void costPerBaseUnitDividesPriceByTotalPackSize() {
        Ingredient tomato = new Ingredient("Crushed tomato", BaseUnit.G,
                new BigDecimal("6"), new BigDecimal("500"), new BigDecimal("9.60"));

        assertThat(tomato.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.0032"));
    }
}
