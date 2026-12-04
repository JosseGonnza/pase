package io.github.jossegonnza.pase.demo;

import io.github.jossegonnza.pase.TestcontainersConfiguration;
import io.github.jossegonnza.pase.support.TestDatabase;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "pase.demo.password=demo secret")
@ActiveProfiles("demo")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class DemoDataTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private DemoData demoData;

    @BeforeEach
    void startFromAnEmptyDatabase() {
        TestDatabase.clean(jdbc);
    }

    @Test
    void fillsTwoRestaurantsWithAMenuToShow() throws Exception {
        demoData.run(null);

        mvc.perform(get("/api/public/restaurants/brunch-club/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sections[*].category", hasItem("Tostas")));
        mvc.perform(get("/api/public/restaurants/menu-house/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sections").isNotEmpty());
    }

    @Test
    void letsTheDemoChefSignInWithThePasswordFromTheEnvironment() throws Exception {
        demoData.run(null);

        Cookie token = mvc.perform(get("/api/auth/csrf")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/auth/login").cookie(token).header("X-XSRF-TOKEN", token.getValue())
                        .param("username", "chef@brunch-club.example")
                        .param("password", "demo secret"))
                .andExpect(status().isNoContent());
    }

    @Test
    void runsTwiceWithoutDuplicatingAnything() throws Exception {
        demoData.run(null);
        demoData.run(null);

        assertThat(jdbc.queryForObject("SELECT count(*) FROM restaurants", Integer.class)).isEqualTo(2);
    }
}
