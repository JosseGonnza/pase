package io.github.jossegonnza.pase.costing;

import io.github.jossegonnza.pase.restaurant.RestaurantRepository;
import io.github.jossegonnza.pase.support.PersistenceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class DishRepositoryTest extends PersistenceTest {

    private final RestaurantSettings settings = new RestaurantSettings(new BigDecimal("10"), new BigDecimal("30"));

    @Autowired
    private IngredientRepository ingredients;

    @Autowired
    private CategoryRepository categories;

    @Autowired
    private DishRepository dishes;

    @Autowired
    private RestaurantRepository restaurants;

    private long brunchClub;
    private long toastId;
    private long baconId;

    @BeforeEach
    void saveAvocadoToast() {
        brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "30");
        toastId = inRestaurant(brunchClub, () -> {
            Ingredient bread = ingredient("Sourdough bread", BaseUnit.G, "1", "1000", "5.00", "100");
            bread.addAllergen(Allergen.GLUTEN);
            Ingredient glutenFreeBread = ingredients.save(
                    ingredient("Gluten-free bread", BaseUnit.G, "1", "500", "6.00", "100"));
            Ingredient avocado = ingredients.save(ingredient("Avocado", BaseUnit.G, "1", "1000", "6.00", "60"));
            Ingredient egg = ingredient("Egg", BaseUnit.UNIT, "30", "1", "7.50", "100");
            egg.addAllergen(Allergen.EGGS);
            Ingredient bacon = ingredients.save(ingredient("Bacon", BaseUnit.G, "1", "1000", "19.00", "100"));
            baconId = bacon.getId();
            ingredients.save(bread);
            ingredients.save(egg);

            Dish toast = new Dish("Avocado toast with egg and bacon", new BigDecimal("12.10"));
            toast.setCategory(categories.save(new Category("Toasts")));
            DishLine breadLine = toast.addLine(bread, new BigDecimal("80"));
            breadLine.setRemovable(false);
            breadLine.setSubstitute(glutenFreeBread, new BigDecimal("60"));
            toast.addLine(avocado, new BigDecimal("60"));
            toast.addLine(egg, new BigDecimal("1"));
            toast.addLine(bacon, new BigDecimal("50"));
            toast.publish();
            return dishes.save(toast).getId();
        });
    }

    @Test
    void keepsCostsAndMarginsAfterReloading() {
        inRestaurant(brunchClub, () -> {
            Dish toast = dishes.findById(toastId).orElseThrow();

            assertThat(toast.costPerPortion()).isEqualByComparingTo(new BigDecimal("2.20"));
            assertThat(toast.foodCostPercent(settings)).isEqualByComparingTo(new BigDecimal("20"));
            assertThat(toast.isPublished()).isTrue();
            assertThat(toast.getCategory().getName()).isEqualTo("Toasts");
            return null;
        });
    }

    @Test
    void keepsLineOrderRemovabilitySubstitutesAndAllergensAfterReloading() {
        inRestaurant(brunchClub, () -> {
            Dish toast = dishes.findById(toastId).orElseThrow();
            DishLine breadLine = toast.getLines().getFirst();

            assertThat(toast.getLines()).hasSize(4);
            assertThat(breadLine.isRemovable()).isFalse();
            assertThat(toast.getLines().get(1).isRemovable()).isTrue();
            assertThat(breadLine.substituteCost())
                    .hasValueSatisfying(cost -> assertThat(cost).isEqualByComparingTo(new BigDecimal("0.72")));
            assertThat(toast.allergens()).containsExactlyInAnyOrder(Allergen.GLUTEN, Allergen.EGGS);
            return null;
        });
    }

    @Test
    void raisingAnIngredientPriceTurnsTheDishRed() {
        inRestaurant(brunchClub, () -> {
            Dish toast = dishes.findById(toastId).orElseThrow();
            assertThat(toast.isOverTarget(restaurants.findById(brunchClub).orElseThrow().settings())).isFalse();
            return null;
        });

        inRestaurant(brunchClub, () -> {
            ingredients.findById(baconId).orElseThrow().changePurchasePrice(new BigDecimal("60.00"));
            return null;
        });

        inRestaurant(brunchClub, () -> {
            Dish toast = dishes.findById(toastId).orElseThrow();
            assertThat(toast.costPerPortion()).isEqualByComparingTo(new BigDecimal("4.25"));
            assertThat(toast.isOverTarget(restaurants.findById(brunchClub).orElseThrow().settings())).isTrue();
            return null;
        });
    }

    private static Ingredient ingredient(String name, BaseUnit unit, String packCount, String packSize,
                                         String price, String yieldPercent) {
        return new Ingredient(name, unit, new BigDecimal(packCount), new BigDecimal(packSize),
                new BigDecimal(price), new BigDecimal(yieldPercent));
    }
}
