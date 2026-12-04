package io.github.jossegonnza.pase.costing;

import io.github.jossegonnza.pase.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IngredientPriceApiTest extends ApiTest {

    @Autowired
    private IngredientRepository ingredients;

    @Autowired
    private DishRepository dishes;

    private long baconId;

    @BeforeEach
    void createBrunchClub() {
        long brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "30");
        insertUser(brunchClub, "chef@brunch.club", "brunch secret");
        baconId = inRestaurant(brunchClub, () -> {
            Ingredient bread = ingredients.save(perKilo("Sourdough bread", "5.00", "100"));
            Ingredient avocado = ingredients.save(perKilo("Avocado", "6.00", "60"));
            Ingredient egg = ingredients.save(new Ingredient("Egg", BaseUnit.UNIT, new BigDecimal("30"),
                    BigDecimal.ONE, new BigDecimal("7.50"), new BigDecimal("100")));
            Ingredient bacon = ingredients.save(perKilo("Bacon", "19.00", "100"));

            Dish toast = new Dish("Avocado toast with egg and bacon", new BigDecimal("12.10"));
            toast.addLine(bread, new BigDecimal("80"));
            toast.addLine(avocado, new BigDecimal("60"));
            toast.addLine(egg, BigDecimal.ONE);
            toast.addLine(bacon, new BigDecimal("50"));
            dishes.save(toast);

            Dish plainToast = new Dish("Toast with olive oil", new BigDecimal("3.30"));
            plainToast.addLine(bread, new BigDecimal("80"));
            dishes.save(plainToast);
            return bacon.getId();
        });
    }

    @Test
    void raisingThePriceShowsWhichDishesGoOverTarget() throws Exception {
        mvc.perform(patch("/api/ingredients/{id}/price", baconId).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"purchasePrice\": 60.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredient.costPerBaseUnit").value(0.06))
                .andExpect(jsonPath("$.dishes[*].name", contains("Avocado toast with egg and bacon")))
                .andExpect(jsonPath("$.dishes[0].costPerPortion").value(4.25))
                .andExpect(jsonPath("$.dishes[0].foodCostPercent").value(38.6))
                .andExpect(jsonPath("$.dishes[0].overTarget").value(true));
    }

    private static Ingredient perKilo(String name, String price, String yieldPercent) {
        return new Ingredient(name, BaseUnit.G, BigDecimal.ONE, new BigDecimal("1000"),
                new BigDecimal(price), new BigDecimal(yieldPercent));
    }

    @Test
    void cannotTouchTheIngredientsOfAnotherRestaurant() throws Exception {
        long menuHouse = insertRestaurant("Menu House", "menu-house", "10", "32");
        long lentilsId = inRestaurant(menuHouse, () -> ingredients.save(perKilo("Lentils", "3.00", "100")).getId());

        mvc.perform(patch("/api/ingredients/{id}/price", lentilsId).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"purchasePrice\": 0.01}"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));

        BigDecimal price = inRestaurant(menuHouse, () -> ingredients.findById(lentilsId).orElseThrow().getPurchasePrice());
        assertThat(price).isEqualByComparingTo("3.00");
    }

    @Test
    void keepsTheNewPrice() throws Exception {
        mvc.perform(patch("/api/ingredients/{id}/price", baconId).with(signedIn("chef@brunch.club", "brunch secret"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"purchasePrice\": 21.50}"));

        mvc.perform(get("/api/ingredients").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(jsonPath("$[?(@.name == 'Bacon')].purchasePrice", contains(21.5)));
    }

    @Test
    void rejectsANegativePrice() throws Exception {
        mvc.perform(patch("/api/ingredients/{id}/price", baconId).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"purchasePrice\": -1}"))
                .andExpect(status().isBadRequest());
    }
}
