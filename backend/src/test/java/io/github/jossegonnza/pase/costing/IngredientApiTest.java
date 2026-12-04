package io.github.jossegonnza.pase.costing;

import io.github.jossegonnza.pase.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.MediaType;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IngredientApiTest extends ApiTest {

    @Autowired
    private IngredientRepository ingredients;

    @BeforeEach
    void createTwoKitchens() {
        long brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "30");
        insertUser(brunchClub, "chef@brunch.club", "brunch secret");
        inRestaurant(brunchClub, () -> {
            Ingredient avocado = ingredient("Avocado", "6.00");
            avocado.chooseEmoji("🥑");
            ingredients.save(avocado);
            Ingredient bread = ingredient("Sourdough bread", "5.00");
            bread.addAllergen(Allergen.GLUTEN);
            return ingredients.save(bread);
        });

        long menuHouse = insertRestaurant("Menu House", "menu-house", "10", "32");
        inRestaurant(menuHouse, () -> ingredients.save(ingredient("Lentils", "3.00")));
    }

    @Test
    void listsOnlyTheIngredientsOfTheSignedInRestaurant() throws Exception {
        mvc.perform(get("/api/ingredients").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", contains("Avocado", "Sourdough bread")))
                .andExpect(jsonPath("$[0].emoji").value("🥑"))
                .andExpect(jsonPath("$[1].emoji").doesNotExist())
                .andExpect(jsonPath("$[1].baseUnit").value("G"))
                .andExpect(jsonPath("$[1].costPerBaseUnit").value(0.005))
                .andExpect(jsonPath("$[1].allergens", contains("GLUTEN")));
    }

    private static Ingredient ingredient(String name, String pricePerKilo) {
        return new Ingredient(name, BaseUnit.G, BigDecimal.ONE, new BigDecimal("1000"),
                new BigDecimal(pricePerKilo), new BigDecimal("100"));
    }

    @Test
    void offersTheClosedListOfEmojisByFamily() throws Exception {
        mvc.perform(get("/api/ingredients/emojis").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].family").value("VEGETABLES"))
                .andExpect(jsonPath("$[0].emojis", hasItem("🧅")))
                .andExpect(jsonPath("$[*].family", hasItem("FISH_SEAFOOD")));
    }

    @Test
    void createsAnIngredientAsTheDeliveryNoteSaysIt() throws Exception {
        mvc.perform(post("/api/ingredients").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Grated cheese", "emoji": "🧀", "baseUnit": "G", "purchaseFormat": "Bag",
                                 "packCount": 6, "packSize": 500, "purchasePrice": 42.00, "yieldPercent": 100,
                                 "allergens": ["MILK"]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/ingredients/\\d+")))
                .andExpect(jsonPath("$.name").value("Grated cheese"))
                .andExpect(jsonPath("$.emoji").value("🧀"))
                .andExpect(jsonPath("$.purchaseFormat").value("Bag"))
                .andExpect(jsonPath("$.costPerBaseUnit").value(0.014))
                .andExpect(jsonPath("$.allergens", contains("MILK")));

        mvc.perform(get("/api/ingredients").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(jsonPath("$[*].name", hasItem("Grated cheese")));
    }
}
