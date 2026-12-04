package io.github.jossegonnza.pase.costing;

import io.github.jossegonnza.pase.support.PersistenceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class IngredientRepositoryTest extends PersistenceTest {

    @Autowired
    private IngredientRepository ingredients;

    private long brunchClub;

    @BeforeEach
    void createRestaurant() {
        brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "28");
    }

    @Test
    void savesAnIngredientWithItsAllergensAndCost() {
        long flourId = inRestaurant(brunchClub, () -> {
            Ingredient flour = new Ingredient("Wheat flour", BaseUnit.G,
                    new BigDecimal("1"), new BigDecimal("25000"), new BigDecimal("18.75"), new BigDecimal("100"));
            flour.addAllergen(Allergen.GLUTEN);
            return ingredients.save(flour).getId();
        });

        inRestaurant(brunchClub, () -> {
            Ingredient flour = ingredients.findById(flourId).orElseThrow();
            assertThat(flour.costPerBaseUnit()).isEqualByComparingTo(new BigDecimal("0.00075"));
            assertThat(flour.allergens()).containsExactly(Allergen.GLUTEN);
            return null;
        });
    }

    @Test
    void assignsTheCurrentRestaurantOnSave() {
        long saltId = inRestaurant(brunchClub, () -> ingredients.save(new Ingredient("Salt", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("1000"), BigDecimal.ZERO, new BigDecimal("100"))).getId());

        Long restaurantId = jdbc.queryForObject("SELECT restaurant_id FROM components WHERE id = ?", Long.class, saltId);

        assertThat(restaurantId).isEqualTo(brunchClub);
    }

    @Test
    void savesTheChosenEmoji() {
        long onionId = inRestaurant(brunchClub, () -> {
            Ingredient onion = new Ingredient("Red onion", BaseUnit.G,
                    new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("2.00"), new BigDecimal("80"));
            onion.chooseEmoji("🧅");
            return ingredients.save(onion).getId();
        });

        String emoji = inRestaurant(brunchClub, () -> ingredients.findById(onionId).orElseThrow().getEmoji().orElseThrow());

        assertThat(emoji).isEqualTo("🧅");
    }
}
