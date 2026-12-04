package io.github.jossegonnza.pase.support;

import io.github.jossegonnza.pase.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public abstract class PersistenceTest {

    @Autowired
    protected JdbcTemplate jdbc;

    @BeforeEach
    void cleanDatabase() {
        jdbc.execute("TRUNCATE restaurants RESTART IDENTITY CASCADE");
    }

    protected long insertRestaurant(String name, String slug, String vatRate, String targetFoodCost) {
        return jdbc.queryForObject(
                "INSERT INTO restaurants (name, slug, vat_rate, target_food_cost) VALUES (?, ?, ?::numeric, ?::numeric) RETURNING id",
                Long.class, name, slug, vatRate, targetFoodCost);
    }
}
