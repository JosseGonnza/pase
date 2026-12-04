package io.github.jossegonnza.pase.restaurant;

import io.github.jossegonnza.pase.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RestaurantApiTest extends ApiTest {

    @BeforeEach
    void createBrunchClub() {
        long brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "30");
        insertUser(brunchClub, "chef@brunch.club", "brunch secret");
    }

    @Test
    void showsAndChangesTheSettingsOfTheRestaurant() throws Exception {
        mvc.perform(get("/api/restaurant").session(signIn("chef@brunch.club", "brunch secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Brunch Club"))
                .andExpect(jsonPath("$.slug").value("brunch-club"))
                .andExpect(jsonPath("$.vatRate").value(10))
                .andExpect(jsonPath("$.targetFoodCost").value(30));

        mvc.perform(put("/api/restaurant/settings").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vatRate\": 10, \"targetFoodCost\": 25}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetFoodCost").value(25));
    }

    @ParameterizedTest
    @CsvSource({"-1, 30", "101, 30", "10, 0", "10, 101", "10, 30.555"})
    void refusesSettingsThatMakeNoSense(String vatRate, String targetFoodCost) throws Exception {
        mvc.perform(put("/api/restaurant/settings").with(signedIn("chef@brunch.club", "brunch secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"vatRate\": %s, \"targetFoodCost\": %s}".formatted(vatRate, targetFoodCost)))
                .andExpect(status().isBadRequest());
    }
}
