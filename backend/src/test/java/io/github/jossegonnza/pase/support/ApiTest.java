package io.github.jossegonnza.pase.support;

import io.github.jossegonnza.pase.TestcontainersConfiguration;
import io.github.jossegonnza.pase.tenancy.TenantScope;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.util.function.Supplier;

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

    protected <T> T inRestaurant(long restaurantId, Supplier<T> work) {
        return tenantScope.inRestaurant(restaurantId, work);
    }
}
