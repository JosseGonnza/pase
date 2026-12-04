package io.github.jossegonnza.pase.support;

import org.springframework.jdbc.core.JdbcTemplate;

public final class TestDatabase {

    private TestDatabase() {
    }

    public static void clean(JdbcTemplate jdbc) {
        jdbc.execute("TRUNCATE restaurants RESTART IDENTITY CASCADE");
    }

    public static long insertRestaurant(JdbcTemplate jdbc, String name, String slug, String vatRate,
                                        String targetFoodCost) {
        return jdbc.queryForObject(
                "INSERT INTO restaurants (name, slug, vat_rate, target_food_cost) VALUES (?, ?, ?::numeric, ?::numeric) RETURNING id",
                Long.class, name, slug, vatRate, targetFoodCost);
    }
}
