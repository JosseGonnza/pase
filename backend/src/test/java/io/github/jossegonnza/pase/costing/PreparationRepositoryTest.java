package io.github.jossegonnza.pase.costing;

import io.github.jossegonnza.pase.support.PersistenceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreparationRepositoryTest extends PersistenceTest {

    @Autowired
    private IngredientRepository ingredients;

    @Autowired
    private PreparationRepository preparations;

    private long brunchClub;
    private long mayonnaiseId;
    private long tunaMixId;

    @BeforeEach
    void saveTunaMix() {
        brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "28");
        inRestaurant(brunchClub, () -> {
            Ingredient oil = ingredients.save(ingredient("Sunflower oil", BaseUnit.ML, "1", "1000", "2.50", "100"));
            Ingredient egg = ingredient("Egg", BaseUnit.UNIT, "30", "1", "6.90", "100");
            egg.addAllergen(Allergen.EGGS);
            ingredients.save(egg);
            Ingredient tuna = ingredient("Canned tuna", BaseUnit.G, "1", "900", "9.00", "100");
            tuna.addAllergen(Allergen.FISH);
            ingredients.save(tuna);
            Ingredient redOnion = ingredients.save(ingredient("Red onion", BaseUnit.G, "1", "1000", "2.00", "80"));

            Preparation mayonnaise = new Preparation("Mayonnaise", BaseUnit.G, new BigDecimal("250"));
            mayonnaise.addLine(oil, new BigDecimal("200"));
            mayonnaise.addLine(egg, new BigDecimal("2"));
            mayonnaiseId = preparations.save(mayonnaise).getId();

            Preparation tunaMix = new Preparation("Tuna mix", BaseUnit.G, new BigDecimal("500"));
            tunaMix.addLine(mayonnaise, new BigDecimal("100"));
            tunaMix.addLine(tuna, new BigDecimal("350"));
            tunaMix.addLine(redOnion, new BigDecimal("50"));
            tunaMixId = preparations.save(tunaMix).getId();
            return null;
        });
    }

    @Test
    void keepsCostAndAllergensOfNestedPreparationsAfterReloading() {
        inRestaurant(brunchClub, () -> {
            Preparation tunaMix = preparations.findById(tunaMixId).orElseThrow();
            assertThat(tunaMix.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.008018"));
            assertThat(tunaMix.allergens()).containsExactlyInAnyOrder(Allergen.EGGS, Allergen.FISH);
            return null;
        });
    }

    @Test
    void stillRejectsCyclesAfterReloading() {
        inRestaurant(brunchClub, () -> {
            Preparation tunaMix = preparations.findById(tunaMixId).orElseThrow();
            Preparation mayonnaise = preparations.findById(mayonnaiseId).orElseThrow();

            assertThatThrownBy(() -> mayonnaise.addLine(tunaMix, new BigDecimal("10")))
                    .isInstanceOf(IllegalArgumentException.class);
            return null;
        });
    }

    @Test
    void stillRejectsCyclesWhenTheNestedPreparationWasLoadedAsAProxy() {
        inRestaurant(brunchClub, () -> {
            Preparation tunaMix = preparations.findById(tunaMixId).orElseThrow();
            tunaMix.costPerBaseUnit();
            Preparation mayonnaise = preparations.findById(mayonnaiseId).orElseThrow();

            assertThatThrownBy(() -> mayonnaise.addLine(tunaMix, new BigDecimal("10")))
                    .isInstanceOf(IllegalArgumentException.class);
            return null;
        });
    }

    private static Ingredient ingredient(String name, BaseUnit unit, String packCount, String packSize,
                                         String price, String yieldPercent) {
        return new Ingredient(name, unit, new BigDecimal(packCount), new BigDecimal(packSize),
                new BigDecimal(price), new BigDecimal(yieldPercent));
    }
}
