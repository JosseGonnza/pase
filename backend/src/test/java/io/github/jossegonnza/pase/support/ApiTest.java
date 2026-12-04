package io.github.jossegonnza.pase.support;

import io.github.jossegonnza.pase.TestcontainersConfiguration;
import io.github.jossegonnza.pase.tenancy.TenantScope;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.function.Supplier;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class ApiTest {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    private TenantScope tenantScope;

    @BeforeEach
    void cleanDatabase() {
        TestDatabase.clean(jdbc);
    }

    protected long insertRestaurant(String name, String slug, String vatRate, String targetFoodCost) {
        return TestDatabase.insertRestaurant(jdbc, name, slug, vatRate, targetFoodCost);
    }

    protected void insertUser(long restaurantId, String email, String password) {
        TestDatabase.insertUser(jdbc, restaurantId, email, password, true);
    }

    protected MockHttpSession signIn(String email, String password) throws Exception {
        return (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf())
                        .param("username", email)
                        .param("password", password))
                .andReturn().getRequest().getSession();
    }

    protected <T> T inRestaurant(long restaurantId, Supplier<T> work) {
        return tenantScope.inRestaurant(restaurantId, work);
    }
}
