package io.github.jossegonnza.pase.auth;

import io.github.jossegonnza.pase.support.ApiTest;
import io.github.jossegonnza.pase.support.TestDatabase;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthApiTest extends ApiTest {

    private long brunchClub;

    @BeforeEach
    void createStaff() {
        brunchClub = insertRestaurant("Brunch Club", "brunch-club", "10", "30");
        insertUser(brunchClub, "chef@brunch.club", "correct horse battery staple");
    }

    @Test
    void ignoresTheCaseOfTheEmail() throws Exception {
        mvc.perform(post("/api/auth/login").with(csrf())
                        .param("username", "Chef@Brunch.Club")
                        .param("password", "correct horse battery staple"))
                .andExpect(status().isNoContent());
    }

    @Test
    void rejectsADisabledAccount() throws Exception {
        TestDatabase.insertUser(jdbc, brunchClub, "former@brunch.club", "still knows it", false);

        mvc.perform(post("/api/auth/login").with(csrf())
                        .param("username", "former@brunch.club")
                        .param("password", "still knows it"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void acceptsTheCsrfTokenThatTheBrowserReadsFromTheCookie() throws Exception {
        Cookie token = mvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isNoContent())
                .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertThat(token).isNotNull();

        mvc.perform(post("/api/auth/login")
                        .cookie(token)
                        .header("X-XSRF-TOKEN", token.getValue())
                        .param("username", "chef@brunch.club")
                        .param("password", "correct horse battery staple"))
                .andExpect(status().isNoContent());
    }

    @Test
    void rejectsALoginWithoutACsrfToken() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .param("username", "chef@brunch.club")
                        .param("password", "correct horse battery staple"))
                .andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
            "chef@brunch.club, wrong password",
            "nobody@brunch.club, correct horse battery staple"
    })
    void rejectsAWrongPasswordOrAnUnknownEmailInTheSameWay(String email, String password) throws Exception {
        mvc.perform(post("/api/auth/login").with(csrf()).param("username", email).param("password", password))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsPrivateEndpointsWithoutASession() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void signsInAndKnowsWhoIsInWhichRestaurant() throws Exception {
        mvc.perform(post("/api/auth/login").with(csrf())
                        .param("username", "chef@brunch.club")
                        .param("password", "correct horse battery staple"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/auth/me").session(signIn("chef@brunch.club", "correct horse battery staple")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("chef@brunch.club"))
                .andExpect(jsonPath("$.restaurant").value("Brunch Club"));
    }
}
