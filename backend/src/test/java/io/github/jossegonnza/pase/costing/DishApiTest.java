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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DishApiTest extends ApiTest {

    @Autowired
    private IngredientRepository ingredients;

    @Autowired
    private PreparationRepository preparations;

    @Autowired
    private CategoryRepository categories;

    private long bread;
    private long glutenFreeBread;
    private long avocado;
    private long egg;
    private long bacon;
    private long mayonnaise;
    private long toasts;
    private long lentils;
    private long stews;

    @BeforeEach
    void createKitchens() {
        long brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "30");
        insertUser(brunchClub, "chef@brunch.club", "brunch secret");
        inRestaurant(brunchClub, () -> {
            Ingredient sourdough = perKilo("Sourdough bread", "5.00", "100");
            sourdough.addAllergen(Allergen.GLUTEN);
            bread = ingredients.save(sourdough).getId();
            glutenFreeBread = ingredients.save(new Ingredient("Gluten-free bread", BaseUnit.G, BigDecimal.ONE,
                    new BigDecimal("500"), new BigDecimal("6.00"), new BigDecimal("100"))).getId();
            avocado = ingredients.save(perKilo("Avocado", "6.00", "60")).getId();
            Ingredient eggs = new Ingredient("Egg", BaseUnit.UNIT, new BigDecimal("30"), BigDecimal.ONE,
                    new BigDecimal("7.50"), new BigDecimal("100"));
            eggs.addAllergen(Allergen.EGGS);
            Ingredient savedEgg = ingredients.save(eggs);
            egg = savedEgg.getId();
            bacon = ingredients.save(perKilo("Bacon", "19.00", "100")).getId();
            Preparation mayo = new Preparation("Mayonnaise", BaseUnit.G, new BigDecimal("250"));
            mayo.addLine(savedEgg, new BigDecimal("2"));
            mayonnaise = preparations.save(mayo).getId();
            toasts = categories.save(new Category("Toasts")).getId();
            return null;
        });
        long menuHouse = insertRestaurant("Menu House", "menu-house", "10", "32");
        inRestaurant(menuHouse, () -> {
            lentils = ingredients.save(perKilo("Lentils", "3.00", "100")).getId();
            stews = categories.save(new Category("Stews")).getId();
            return null;
        });
    }

    @Test
    void createsADishAndShowsItsCostAndMargin() throws Exception {
        createAvocadoToast()
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Avocado toast"))
                .andExpect(jsonPath("$.categoryId").value(toasts))
                .andExpect(jsonPath("$.costPerPortion").value(2.2))
                .andExpect(jsonPath("$.foodCostPercent").value(20.0))
                .andExpect(jsonPath("$.margin").value(8.8))
                .andExpect(jsonPath("$.overTarget").value(false))
                .andExpect(jsonPath("$.published").value(false))
                .andExpect(jsonPath("$.allergens", contains("GLUTEN", "EGGS")))
                .andExpect(jsonPath("$.lines[*].name", contains("Sourdough bread", "Avocado", "Egg", "Bacon")))
                .andExpect(jsonPath("$.lines[0].removable").value(false))
                .andExpect(jsonPath("$.lines[0].cost").value(0.4))
                .andExpect(jsonPath("$.lines[0].substitute.name").value("Gluten-free bread"))
                .andExpect(jsonPath("$.lines[0].substitute.quantity").value(60))
                .andExpect(jsonPath("$.lines[0].substitute.cost").value(0.72))
                .andExpect(jsonPath("$.lines[0].substitute.allergens").isEmpty())
                .andExpect(jsonPath("$.lines[3].removable").value(true))
                .andExpect(jsonPath("$.lines[3].substitute").doesNotExist());
    }

    @Test
    void listsTheDishesAsAMarginPanel() throws Exception {
        long avocadoToast = idOf(createAvocadoToast());
        mvc.perform(post("/api/dishes").with(signedIn("chef@brunch.club", "brunch secret"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Bacon toast", "salePrice": 3.30,
                         "lines": [{"componentId": %d, "quantity": 80}, {"componentId": %d, "quantity": 50}]}
                        """.formatted(bread, bacon)));

        mvc.perform(get("/api/dishes").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", contains("Avocado toast", "Bacon toast")))
                .andExpect(jsonPath("$[0].category").value("Toasts"))
                .andExpect(jsonPath("$[0].overTarget").value(false))
                .andExpect(jsonPath("$[1].category").doesNotExist())
                .andExpect(jsonPath("$[1].costPerPortion").value(1.35))
                .andExpect(jsonPath("$[1].foodCostPercent").value(45.0))
                .andExpect(jsonPath("$[1].margin").value(1.65))
                .andExpect(jsonPath("$[1].targetFoodCost").value(30))
                .andExpect(jsonPath("$[1].overTarget").value(true));

        mvc.perform(get("/api/dishes/{id}", avocadoToast).session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Smashed avocado on sourdough."))
                .andExpect(jsonPath("$.lines[*].name", contains("Sourdough bread", "Avocado", "Egg", "Bacon")));
    }

    @Test
    void publishesADishOnThePublicMenuAndTakesItOff() throws Exception {
        long avocadoToast = idOf(createAvocadoToast());

        publish(avocadoToast, true).andExpect(status().isOk()).andExpect(jsonPath("$.published").value(true));
        mvc.perform(get("/api/public/restaurants/brunch-club/menu"))
                .andExpect(jsonPath("$.sections[0].dishes[*].name", contains("Avocado toast")));

        publish(avocadoToast, false).andExpect(jsonPath("$.published").value(false));
        mvc.perform(get("/api/public/restaurants/brunch-club/menu"))
                .andExpect(jsonPath("$.sections").isEmpty());
    }

    @Test
    void refusesToPublishADishWithoutLines() throws Exception {
        long empty = idOf(mvc.perform(post("/api/dishes").with(signedIn("chef@brunch.club", "brunch secret"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Daily special\", \"salePrice\": 14.00, \"lines\": []}")));

        publish(empty, true)
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void editsADishWithoutTakingItOffTheMenu() throws Exception {
        long avocadoToast = idOf(createAvocadoToast());
        publish(avocadoToast, true);

        mvc.perform(put("/api/dishes/{id}", avocadoToast).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Avocado and bacon toast", "salePrice": 13.20, "targetFoodCost": 18,
                                 "lines": [{"componentId": %d, "quantity": 80}, {"componentId": %d, "quantity": 60},
                                           {"componentId": %d, "quantity": 50}]}
                                """.formatted(bread, avocado, bacon)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Avocado and bacon toast"))
                .andExpect(jsonPath("$.description").doesNotExist())
                .andExpect(jsonPath("$.categoryId").doesNotExist())
                .andExpect(jsonPath("$.published").value(true))
                .andExpect(jsonPath("$.costPerPortion").value(1.95))
                .andExpect(jsonPath("$.foodCostPercent").value(16.3))
                .andExpect(jsonPath("$.overTarget").value(false))
                .andExpect(jsonPath("$.allergens", contains("GLUTEN")));
    }

    @Test
    void archivesADishAndTakesItOffTheMenu() throws Exception {
        long avocadoToast = idOf(createAvocadoToast());
        publish(avocadoToast, true);

        mvc.perform(delete("/api/dishes/{id}", avocadoToast).with(signedIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/dishes").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/api/public/restaurants/brunch-club/menu"))
                .andExpect(jsonPath("$.sections").isEmpty());
    }

    @Test
    void keepsEveryRestaurantInItsOwnKitchen() throws Exception {
        long avocadoToast = idOf(createAvocadoToast());

        mvc.perform(post("/api/dishes").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Borrowed stew", "salePrice": 9.00,
                                 "lines": [{"componentId": %d, "quantity": 300}]}
                                """.formatted(lentils)))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/dishes").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Toast in the wrong menu", "salePrice": 9.00, "categoryId": %d, "lines": []}
                                """.formatted(stews)))
                .andExpect(status().isBadRequest());

        long menuHouse = jdbc.queryForObject("SELECT id FROM restaurants WHERE slug = 'menu-house'", Long.class);
        insertUser(menuHouse, "cook@menu.house", "menu secret");
        mvc.perform(get("/api/dishes/{id}", avocadoToast).session(signIn("cook@menu.house", "menu secret")))
                .andExpect(status().isNotFound());
    }

    @Test
    void neverLetsAPreparationBeLeftOut() throws Exception {
        mvc.perform(post("/api/dishes").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Egg mayo toast", "salePrice": 6.60,
                                 "lines": [{"componentId": %d, "quantity": 80},
                                           {"componentId": %d, "quantity": 40, "removable": true}]}
                                """.formatted(bread, mayonnaise)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refusesASubstituteQuantityWithoutASubstitute() throws Exception {
        mvc.perform(post("/api/dishes").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Plain toast", "salePrice": 3.30,
                                 "lines": [{"componentId": %d, "quantity": 80, "substituteQuantity": 60}]}
                                """.formatted(bread)))
                .andExpect(status().isBadRequest());
    }

    private ResultActions publish(long dish, boolean published) throws Exception {
        return mvc.perform(put("/api/dishes/{id}/published", dish).with(signedIn("chef@brunch.club", "brunch secret"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"published\": " + published + "}"));
    }

    private ResultActions createAvocadoToast() throws Exception {
        return mvc.perform(post("/api/dishes").with(signedIn("chef@brunch.club", "brunch secret"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Avocado toast", "description": "Smashed avocado on sourdough.",
                         "salePrice": 12.10, "categoryId": %d,
                         "lines": [
                           {"componentId": %d, "quantity": 80, "removable": false,
                            "substituteId": %d, "substituteQuantity": 60},
                           {"componentId": %d, "quantity": 60},
                           {"componentId": %d, "quantity": 1},
                           {"componentId": %d, "quantity": 50}]}
                        """.formatted(toasts, bread, glutenFreeBread, avocado, egg, bacon)));
    }

    private long idOf(ResultActions created) throws Exception {
        return ((Number) JsonPath.read(created.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    private static Ingredient perKilo(String name, String price, String yieldPercent) {
        return new Ingredient(name, BaseUnit.G, BigDecimal.ONE, new BigDecimal("1000"),
                new BigDecimal(price), new BigDecimal(yieldPercent));
    }
}