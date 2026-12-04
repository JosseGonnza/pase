package io.github.jossegonnza.pase.menu;

import io.github.jossegonnza.pase.costing.Allergen;
import io.github.jossegonnza.pase.costing.BaseUnit;
import io.github.jossegonnza.pase.costing.Category;
import io.github.jossegonnza.pase.costing.CategoryRepository;
import io.github.jossegonnza.pase.costing.Dish;
import io.github.jossegonnza.pase.costing.DishRepository;
import io.github.jossegonnza.pase.costing.Ingredient;
import io.github.jossegonnza.pase.costing.IngredientRepository;
import io.github.jossegonnza.pase.costing.Preparation;
import io.github.jossegonnza.pase.costing.PreparationRepository;
import io.github.jossegonnza.pase.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PublicMenuControllerTest extends ApiTest {

    @Autowired
    private IngredientRepository ingredients;

    @Autowired
    private PreparationRepository preparations;

    @Autowired
    private CategoryRepository categories;

    @Autowired
    private DishRepository dishes;

    @BeforeEach
    void createMenus() {
        long brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "30");
        inRestaurant(brunchClub, () -> {
            Ingredient bread = ingredient("Sourdough bread", BaseUnit.G, "5.00", Allergen.GLUTEN);
            Ingredient glutenFreeBread = ingredient("Gluten-free bread", BaseUnit.G, "12.00");
            Ingredient avocado = ingredient("Avocado", BaseUnit.G, "6.00");
            Ingredient egg = ingredient("Egg", BaseUnit.UNIT, "0.25", Allergen.EGGS);
            Ingredient tuna = ingredient("Canned tuna", BaseUnit.G, "10.00", Allergen.FISH);
            Ingredient cheese = ingredient("Cheddar", BaseUnit.G, "14.00", Allergen.MILK);

            Preparation tunaMix = new Preparation("Tuna mix", BaseUnit.G, new BigDecimal("500"));
            tunaMix.addLine(egg, new BigDecimal("2"));
            tunaMix.addLine(tuna, new BigDecimal("450"));
            preparations.save(tunaMix);

            Category toasts = categories.save(new Category("Toasts"));
            Category sandwiches = categories.save(new Category("Sandwiches"));

            Dish toast = new Dish("Avocado toast", new BigDecimal("12.10"));
            toast.setCategory(toasts);
            toast.addLine(bread, new BigDecimal("80")).setSubstitute(glutenFreeBread, null);
            toast.getLines().getFirst().setRemovable(false);
            toast.addLine(avocado, new BigDecimal("60"));
            toast.addLine(egg, new BigDecimal("1"));
            toast.publish();
            dishes.save(toast);

            Dish secret = new Dish("Chef's secret", new BigDecimal("20.00"));
            secret.setCategory(toasts);
            secret.addLine(avocado, new BigDecimal("100"));
            dishes.save(secret);

            Dish melt = new Dish("Tuna melt", new BigDecimal("9.90"));
            melt.setCategory(sandwiches);
            melt.addLine(tunaMix, new BigDecimal("120"));
            melt.addLine(cheese, new BigDecimal("30"));
            melt.publish();
            dishes.save(melt);
            return null;
        });

        long menuHouse = insertRestaurant("Menu House", "menu-house", "10", "32");
        inRestaurant(menuHouse, () -> {
            Dish stew = new Dish("Lentil stew", new BigDecimal("11.00"));
            stew.addLine(ingredient("Lentils", BaseUnit.G, "3.00"), new BigDecimal("150"));
            stew.publish();
            return dishes.save(stew);
        });
    }

    @Test
    void groupsPublishedDishesByCategoryWithTheAllergensOfEachLine() throws Exception {
        mvc.perform(get("/api/public/restaurants/brunch-club/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restaurant").value("Brunch Club"))
                .andExpect(jsonPath("$.sections[0].category").value("Toasts"))
                .andExpect(jsonPath("$.sections[0].dishes[0].name").value("Avocado toast"))
                .andExpect(jsonPath("$.sections[0].dishes[0].price").value(12.10))
                .andExpect(jsonPath("$.sections[0].dishes[0].allergens", containsInAnyOrder("GLUTEN", "EGGS")))
                .andExpect(jsonPath("$.sections[0].dishes[0].lines[0].name").value("Sourdough bread"))
                .andExpect(jsonPath("$.sections[0].dishes[0].lines[0].removable").value(false))
                .andExpect(jsonPath("$.sections[0].dishes[0].lines[0].allergens", containsInAnyOrder("GLUTEN")))
                .andExpect(jsonPath("$.sections[0].dishes[0].lines[0].substitute.name").value("Gluten-free bread"))
                .andExpect(jsonPath("$.sections[0].dishes[0].lines[0].substitute.allergens", empty()))
                .andExpect(jsonPath("$.sections[0].dishes[0].lines[1].removable").value(true))
                .andExpect(jsonPath("$.sections[1].category").value("Sandwiches"))
                .andExpect(jsonPath("$.sections[1].dishes[0].lines[0].name").value("Tuna mix"))
                .andExpect(jsonPath("$.sections[1].dishes[0].lines[0].removable").value(false))
                .andExpect(jsonPath("$.sections[1].dishes[0].lines[0].allergens", containsInAnyOrder("EGGS", "FISH")));
    }

    @Test
    void answersNotFoundWithAProblemDetailForAnUnknownRestaurant() throws Exception {
        mvc.perform(get("/api/public/restaurants/nowhere/menu"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void leavesOutUnpublishedDishes() throws Exception {
        mvc.perform(get("/api/public/restaurants/brunch-club/menu"))
                .andExpect(jsonPath("$.sections[0].dishes[*].name", contains("Avocado toast")));
    }

    @Test
    void showsOnlyTheDishesOfTheRequestedRestaurant() throws Exception {
        mvc.perform(get("/api/public/restaurants/menu-house/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restaurant").value("Menu House"))
                .andExpect(jsonPath("$.sections[*].dishes[*].name", contains("Lentil stew")));
    }

    @Test
    void neverExposesCostsOrMargins() throws Exception {
        String body = mvc.perform(get("/api/public/restaurants/brunch-club/menu"))
                .andReturn().getResponse().getContentAsString();

        assertThat(body).doesNotContainIgnoringCase("cost")
                .doesNotContainIgnoringCase("margin")
                .doesNotContainIgnoringCase("purchase")
                .doesNotContainIgnoringCase("target");
    }

    @Test
    void asksBrowsersAndProxiesNotToStoreTheMenu() throws Exception {
        mvc.perform(get("/api/public/restaurants/brunch-club/menu"))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"));
    }

    private Ingredient ingredient(String name, BaseUnit unit, String pricePerKiloOrUnit, Allergen... allergens) {
        String packSize = unit == BaseUnit.UNIT ? "1" : "1000";
        Ingredient ingredient = new Ingredient(name, unit, BigDecimal.ONE, new BigDecimal(packSize),
                new BigDecimal(pricePerKiloOrUnit), new BigDecimal("100"));
        for (Allergen allergen : allergens) {
            ingredient.addAllergen(allergen);
        }
        return ingredients.save(ingredient);
    }
}
