package io.github.jossegonnza.pase.auth;

import io.github.jossegonnza.pase.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LoginThrottleTest extends ApiTest {

    private static final String PASSWORD = "correct horse battery staple";

    @BeforeEach
    void createStaff() {
        long brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "30");
        insertUser(brunchClub, "chef@brunch.club", PASSWORD);
    }

    @Test
    void slowsDownAnAddressAfterFiveFailedAttempts() throws Exception {
        for (int attempt = 0; attempt < 5; attempt++) {
            mvc.perform(login("chef@brunch.club", "guess " + attempt).with(from("203.0.113.7")))
                    .andExpect(status().isUnauthorized());
        }

        mvc.perform(login("chef@brunch.club", PASSWORD).with(from("203.0.113.7")))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));
    }

    @Test
    void keepsOtherAddressesOutOfTheBlock() throws Exception {
        for (int attempt = 0; attempt < 5; attempt++) {
            mvc.perform(login("chef@brunch.club", "guess " + attempt).with(from("203.0.113.8")));
        }

        mvc.perform(login("chef@brunch.club", PASSWORD).with(from("203.0.113.9")))
                .andExpect(status().isNoContent());
    }

    @Test
    void doesNotCountTheStaffWhoSignInFromTheSameKitchen() throws Exception {
        for (int cook = 0; cook < 6; cook++) {
            mvc.perform(login("chef@brunch.club", PASSWORD).with(from("198.51.100.20")))
                    .andExpect(status().isNoContent());
        }
    }
}
