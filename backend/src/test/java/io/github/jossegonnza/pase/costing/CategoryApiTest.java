package io.github.jossegonnza.pase.costing;

import com.jayway.jsonpath.JsonPath;
import io.github.jossegonnza.pase.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CategoryApiTest extends ApiTest {

    @BeforeEach
    void createBrunchClub() {
        long brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "30");
        insertUser(brunchClub, "chef@brunch.club", "brunch secret");
    }

    @Test
    void addsEachNewCategoryAtTheEndOfTheMenu() throws Exception {
        create("Toasts").andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Toasts"));
        create("Sandwiches");
        create("Desserts");

        mvc.perform(get("/api/categories").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", contains("Toasts", "Sandwiches", "Desserts")));
    }

    @Test
    void refusesTwoCategoriesWithTheSameName() throws Exception {
        create("Toasts");

        create("toasts").andExpect(status().isConflict());
    }

    @Test
    void renamesACategory() throws Exception {
        long toasts = idOf(create("Toasts"));

        mvc.perform(put("/api/categories/{id}", toasts).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Toasts and bruschettas\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Toasts and bruschettas"));
    }

    @Test
    void refusesToRenameACategoryWithANameAlreadyTaken() throws Exception {
        create("Toasts");
        long sandwiches = idOf(create("Sandwiches"));

        mvc.perform(put("/api/categories/{id}", sandwiches).with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"TOASTS\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void reordersTheCategoriesOfTheMenu() throws Exception {
        long toasts = idOf(create("Toasts"));
        long sandwiches = idOf(create("Sandwiches"));
        long desserts = idOf(create("Desserts"));

        mvc.perform(put("/api/categories/order").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryIds\": [%d, %d, %d]}".formatted(desserts, toasts, sandwiches)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", contains("Desserts", "Toasts", "Sandwiches")));
    }

    @Test
    void refusesAnOrderThatForgetsACategory() throws Exception {
        long toasts = idOf(create("Toasts"));
        create("Sandwiches");

        mvc.perform(put("/api/categories/order").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryIds\": [%d]}".formatted(toasts)))
                .andExpect(status().isBadRequest());
    }

    private ResultActions create(String name) throws Exception {
        return mvc.perform(post("/api/categories").with(signedIn("chef@brunch.club", "brunch secret"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"" + name + "\"}"));
    }

    private long idOf(ResultActions created) throws Exception {
        return ((Number) JsonPath.read(created.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }
}