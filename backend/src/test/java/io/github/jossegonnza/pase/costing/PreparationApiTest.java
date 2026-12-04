package io.github.jossegonnza.pase.costing;

import com.jayway.jsonpath.JsonPath;
import io.github.jossegonnza.pase.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PreparationApiTest extends ApiTest {

    @Autowired
    private IngredientRepository ingredients;

    private long oil;
    private long egg;
    private long tuna;
    private long lentils;

    @BeforeEach
    void createPantries() {
        long brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "30");
        insertUser(brunchClub, "chef@brunch.club", "brunch secret");
        oil = inRestaurant(brunchClub, () -> ingredients.save(new Ingredient("Sunflower oil", BaseUnit.ML,
                BigDecimal.ONE, new BigDecimal("1000"), new BigDecimal("2.50"), new BigDecimal("100"))).getId());
        egg = inRestaurant(brunchClub, () -> {
            Ingredient egg = new Ingredient("Egg", BaseUnit.UNIT,
                    new BigDecimal("30"), BigDecimal.ONE, new BigDecimal("7.50"), new BigDecimal("100"));
            egg.addAllergen(Allergen.EGGS);
            return ingredients.save(egg).getId();
        });
        tuna = inRestaurant(brunchClub, () -> {
            Ingredient tuna = new Ingredient("Canned tuna", BaseUnit.G,
                    BigDecimal.ONE, new BigDecimal("900"), new BigDecimal("9.00"), new BigDecimal("100"));
            tuna.addAllergen(Allergen.FISH);
            return ingredients.save(tuna).getId();
        });
        long menuHouse = insertRestaurant("Menu House", "menu-house", "10", "32");
        lentils = inRestaurant(menuHouse, () -> ingredients.save(new Ingredient("Lentils", BaseUnit.G,
                BigDecimal.ONE, new BigDecimal("1000"), new BigDecimal("3.00"), new BigDecimal("100"))).getId());
    }

    @Test
    void createsAPreparationFromIngredients() throws Exception {
        createMayonnaise()
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Mayonnaise"))
                .andExpect(jsonPath("$.yieldQuantity").value(250))
                .andExpect(jsonPath("$.method").value("Emulsify the oil slowly into the egg."))
                .andExpect(jsonPath("$.costPerBaseUnit").value(0.004))
                .andExpect(jsonPath("$.allergens", contains("EGGS")))
                .andExpect(jsonPath("$.lines[*].name", contains("Sunflower oil", "Egg")))
                .andExpect(jsonPath("$.lines[1].type").value("INGREDIENT"))
                .andExpect(jsonPath("$.lines[1].baseUnit").value("UNIT"))
                .andExpect(jsonPath("$.lines[1].quantity").value(2))
                .andExpect(jsonPath("$.lines[1].cost").value(0.5));
    }

    @Test
    void listsThePreparationsAndShowsOneWithItsLines() throws Exception {
        long mayonnaise = idOf(createMayonnaise());

        mvc.perform(get("/api/preparations").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", contains("Mayonnaise")))
                .andExpect(jsonPath("$[0].costPerBaseUnit").value(0.004))
                .andExpect(jsonPath("$[0].allergens", contains("EGGS")));

        mvc.perform(get("/api/preparations/{id}", mayonnaise).session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[*].name", contains("Sunflower oil", "Egg")));
    }

    @Test
    void editsTheRecipe() throws Exception {
        long mayonnaise = idOf(createMayonnaise());

        mvc.perform(put("/api/preparations/{id}", mayonnaise).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Light mayonnaise", "baseUnit": "G", "yieldQuantity": 200,
                                 "lines": [{"componentId": %d, "quantity": 2}, {"componentId": %d, "quantity": 100}]}
                                """.formatted(egg, oil)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Light mayonnaise"))
                .andExpect(jsonPath("$.method").doesNotExist())
                .andExpect(jsonPath("$.lines[*].name", contains("Egg", "Sunflower oil")))
                .andExpect(jsonPath("$.costPerBaseUnit").value(0.00375));
    }

    @Test
    void neverChangesTheBaseUnit() throws Exception {
        long mayonnaise = idOf(createMayonnaise());

        mvc.perform(put("/api/preparations/{id}", mayonnaise).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Mayonnaise", "baseUnit": "ML", "yieldQuantity": 250, "lines": []}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refusesARecipeThatContainsItself() throws Exception {
        long mayonnaise = idOf(createMayonnaise());
        long tunaMix = idOf(mvc.perform(post("/api/preparations").with(signedIn("chef@brunch.club", "brunch secret"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Tuna mix", "baseUnit": "G", "yieldQuantity": 500,
                         "lines": [{"componentId": %d, "quantity": 100}, {"componentId": %d, "quantity": 350}]}
                        """.formatted(mayonnaise, tuna))));

        mvc.perform(put("/api/preparations/{id}", mayonnaise).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Mayonnaise", "baseUnit": "G", "yieldQuantity": 250,
                                 "lines": [{"componentId": %d, "quantity": 10}]}
                                """.formatted(tunaMix)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("A preparation cannot contain itself"));
    }

    @Test
    void refusesIngredientsFromAnotherRestaurant() throws Exception {
        mvc.perform(post("/api/preparations").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Lentil stew", "baseUnit": "G", "yieldQuantity": 3000,
                                 "lines": [{"componentId": %d, "quantity": 500}]}
                                """.formatted(lentils)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refusesANameThatAnIngredientAlreadyHas() throws Exception {
        mvc.perform(post("/api/preparations").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "egg", "baseUnit": "G", "yieldQuantity": 100, "lines": []}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void savesAnEmptyRecipeAsADraft() throws Exception {
        mvc.perform(post("/api/preparations").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Romesco", "baseUnit": "G", "yieldQuantity": 600, "lines": []}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.costPerBaseUnit").value(0));
    }

    @Test
    void archivesAPreparationInsteadOfDeletingIt() throws Exception {
        long mayonnaise = idOf(createMayonnaise());

        mvc.perform(delete("/api/preparations/{id}", mayonnaise).with(signedIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/preparations").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void offersIngredientsAndPreparationsTogetherForTheRecipeEditor() throws Exception {
        createMayonnaise();

        mvc.perform(get("/api/components").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", contains("Canned tuna", "Egg", "Mayonnaise", "Sunflower oil")))
                .andExpect(jsonPath("$[2].type").value("PREPARATION"))
                .andExpect(jsonPath("$[2].allergens", contains("EGGS")))
                .andExpect(jsonPath("$[1].baseUnit").value("UNIT"));
    }

    private ResultActions createMayonnaise() throws Exception {
        return mvc.perform(post("/api/preparations").with(signedIn("chef@brunch.club", "brunch secret"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Mayonnaise", "baseUnit": "G", "yieldQuantity": 250,
                         "method": "Emulsify the oil slowly into the egg.",
                         "lines": [{"componentId": %d, "quantity": 200}, {"componentId": %d, "quantity": 2}]}
                        """.formatted(oil, egg)));
    }

    private long idOf(ResultActions created) throws Exception {
        return ((Number) JsonPath.read(
                created.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }
}