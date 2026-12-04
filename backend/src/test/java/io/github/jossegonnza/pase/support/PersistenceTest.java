package io.github.jossegonnza.pase.support;

import io.github.jossegonnza.pase.TestcontainersConfiguration;
import io.github.jossegonnza.pase.tenancy.RestaurantTenantResolver;
import io.github.jossegonnza.pase.tenancy.TenantContext;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

@DataJpaTest
@Import({TestcontainersConfiguration.class, RestaurantTenantResolver.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public abstract class PersistenceTest {

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    private TransactionTemplate transaction;

    @BeforeEach
    void cleanDatabase() {
        jdbc.execute("TRUNCATE restaurants RESTART IDENTITY CASCADE");
    }

    protected long insertRestaurant(String name, String slug, String vatRate, String targetFoodCost) {
        return jdbc.queryForObject(
                "INSERT INTO restaurants (name, slug, vat_rate, target_food_cost) VALUES (?, ?, ?::numeric, ?::numeric) RETURNING id",
                Long.class, name, slug, vatRate, targetFoodCost);
    }

    protected <T> T withoutRestaurant(Supplier<T> work) {
        return transaction.execute(status -> work.get());
    }

    protected <T> T inRestaurant(long restaurantId, Supplier<T> work) {
        TenantContext.set(restaurantId);
        try {
            return transaction.execute(status -> work.get());
        } finally {
            TenantContext.clear();
        }
    }
}
