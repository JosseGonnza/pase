package io.github.jossegonnza.pase.support;

import io.github.jossegonnza.pase.TestcontainersConfiguration;
import io.github.jossegonnza.pase.tenancy.RestaurantTenantResolver;
import io.github.jossegonnza.pase.tenancy.TenantScope;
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
@Import({TestcontainersConfiguration.class, RestaurantTenantResolver.class, TenantScope.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public abstract class PersistenceTest {

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    private TransactionTemplate transaction;

    @Autowired
    private TenantScope tenantScope;

    @BeforeEach
    void cleanDatabase() {
        TestDatabase.clean(jdbc);
    }

    protected long insertRestaurant(String name, String slug, String vatRate, String targetFoodCost) {
        return TestDatabase.insertRestaurant(jdbc, name, slug, vatRate, targetFoodCost);
    }

    protected <T> T withoutRestaurant(Supplier<T> work) {
        return transaction.execute(status -> work.get());
    }

    protected <T> T inRestaurant(long restaurantId, Supplier<T> work) {
        return tenantScope.inRestaurant(restaurantId, work);
    }
}
