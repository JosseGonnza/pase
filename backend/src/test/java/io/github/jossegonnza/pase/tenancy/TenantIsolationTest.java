package io.github.jossegonnza.pase.tenancy;

import io.github.jossegonnza.pase.costing.BaseUnit;
import io.github.jossegonnza.pase.costing.Ingredient;
import io.github.jossegonnza.pase.costing.IngredientRepository;
import io.github.jossegonnza.pase.support.PersistenceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TenantIsolationTest extends PersistenceTest {

    @Autowired
    private IngredientRepository ingredients;

    private long brunchClub;
    private long menuHouse;
    private long avocadoId;

    @BeforeEach
    void createTwoRestaurants() {
        brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "28");
        menuHouse = insertRestaurant("Menu House", "menu-house", "10", "32");
        avocadoId = inRestaurant(brunchClub, () -> ingredients.save(avocado()).getId());
    }

    @Test
    void aRestaurantCannotSeeTheIngredientsOfAnother() {
        inRestaurant(menuHouse, () -> {
            assertThat(ingredients.findById(avocadoId)).isEmpty();
            assertThat(ingredients.findAll()).isEmpty();
            return null;
        });
    }

    @Test
    void withoutARestaurantNothingIsVisible() {
        withoutRestaurant(() -> {
            assertThat(ingredients.findAll()).isEmpty();
            return null;
        });
    }

    @Test
    void withoutARestaurantNothingCanBeSaved() {
        assertThatThrownBy(() -> withoutRestaurant(() -> ingredients.saveAndFlush(avocado())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private static Ingredient avocado() {
        return new Ingredient("Avocado", BaseUnit.G,
                new BigDecimal("1"), new BigDecimal("1000"), new BigDecimal("6.00"), new BigDecimal("60"));
    }
}
