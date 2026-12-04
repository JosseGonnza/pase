package io.github.jossegonnza.pase.costing;

import io.github.jossegonnza.pase.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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

    @ParameterizedTest(name = "{0} = {1}")
    @CsvSource(delimiter = '|', value = {
            "name           | ''",
            "name           | null",
            "baseUnit       | null",
            "baseUnit       | 'KG'",
            "purchaseFormat | 'A box of forty-one letters, far too long'",
            "packSize       | 0",
            "packSize       | null",
            "purchasePrice  | -1",
            "purchasePrice  | 9.999",
            "yieldPercent   | 0",
            "yieldPercent   | 101",
            "emoji          | '🍔'"
    })
    void rejectsAnIngredientThatMakesNoSense(String field, String value) throws Exception {
        Map<String, String> cheese = new LinkedHashMap<>(Map.of(
                "name", "'Grated cheese'", "baseUnit", "'G'", "packSize", "1000",
                "purchasePrice", "14.00", "yieldPercent", "100"));
        cheese.put(field, value);
        String json = cheese.entrySet().stream()
                .map(entry -> "\"" + entry.getKey() + "\": " + entry.getValue().replace('\'', '"'))
                .collect(Collectors.joining(", ", "{", "}"));

        mvc.perform(post("/api/ingredients").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void refusesASecondIngredientWithTheSameName() throws Exception {
        mvc.perform(post("/api/ingredients").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "avocado", "baseUnit": "G", "packSize": 1000, "purchasePrice": 7.00,
                                 "yieldPercent": 65}
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void letsAnotherRestaurantUseTheSameName() throws Exception {
        insertUser(jdbc.queryForObject("SELECT id FROM restaurants WHERE slug = 'menu-house'", Long.class),
                "cook@menu.house", "menu secret");

        mvc.perform(post("/api/ingredients").with(signedIn("cook@menu.house", "menu secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Avocado", "baseUnit": "G", "packSize": 1000, "purchasePrice": 7.00,
                                 "yieldPercent": 65}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void editsEverythingButTheBaseUnit() throws Exception {
        mvc.perform(put("/api/ingredients/{id}", idOf("Avocado")).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Hass avocado", "emoji": "🥑", "baseUnit": "G", "purchaseFormat": "Box",
                                 "packCount": 4, "packSize": 250, "purchasePrice": 8.00, "yieldPercent": 50,
                                 "allergens": []}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Hass avocado"))
                .andExpect(jsonPath("$.purchaseFormat").value("Box"))
                .andExpect(jsonPath("$.costPerBaseUnit").value(0.016));
    }

    @Test
    void tellsWhichFieldsAreWrong() throws Exception {
        mvc.perform(post("/api/ingredients").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "baseUnit": "G", "packSize": 1000, "purchasePrice": 6.00,
                                 "yieldPercent": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("name", "yieldPercent")));
    }

    @Test
    void refusesAnEmptyAllergen() throws Exception {
        mvc.perform(post("/api/ingredients").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Mystery sauce", "baseUnit": "G", "packSize": 1000, "purchasePrice": 6.00,
                                 "yieldPercent": 100, "allergens": [null]}
                                """))
                .andExpect(status().isBadRequest());
    }

    private long idOf(String name) {
        return jdbc.queryForObject("SELECT id FROM components WHERE name = ?", Long.class, name);
    }

    @Test
    void neverChangesTheBaseUnit() throws Exception {
        mvc.perform(put("/api/ingredients/{id}", idOf("Avocado")).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Avocado", "baseUnit": "UNIT", "packSize": 1, "purchasePrice": 0.90,
                                 "yieldPercent": 60}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refusesToTakeTheNameOfAnotherIngredientButKeepsItsOwn() throws Exception {
        String avocado = """
                {"name": "%s", "baseUnit": "G", "packSize": 1000, "purchasePrice": 6.00, "yieldPercent": 60}
                """;
        mvc.perform(put("/api/ingredients/{id}", idOf("Avocado")).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(avocado.formatted("Sourdough Bread")))
                .andExpect(status().isConflict());

        mvc.perform(put("/api/ingredients/{id}", idOf("Avocado")).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(avocado.formatted("AVOCADO")))
                .andExpect(status().isOk());
    }

    @Test
    void cannotEditTheIngredientsOfAnotherRestaurant() throws Exception {
        mvc.perform(put("/api/ingredients/{id}", idOf("Lentils")).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Stolen lentils", "baseUnit": "G", "packSize": 1000, "purchasePrice": 0.01,
                                 "yieldPercent": 100}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void archivesAnIngredientInsteadOfDeletingIt() throws Exception {
        mvc.perform(delete("/api/ingredients/{id}", idOf("Avocado")).with(signedIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/ingredients").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(jsonPath("$[*].name", contains("Sourdough bread")));
        assertThat(jdbc.queryForObject("SELECT archived FROM components WHERE name = 'Avocado'", Boolean.class)).isTrue();
    }
}
