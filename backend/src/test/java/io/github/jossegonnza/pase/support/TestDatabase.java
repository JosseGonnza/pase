package io.github.jossegonnza.pase.support;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

public final class TestDatabase {

    private static final PasswordEncoder PASSWORDS = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    private TestDatabase() {
    }

    public static void clean(JdbcTemplate jdbc) {
        jdbc.execute("TRUNCATE restaurants RESTART IDENTITY CASCADE");
    }

    public static void insertUser(JdbcTemplate jdbc, long restaurantId, String email, String password, boolean enabled) {
        jdbc.update("INSERT INTO users (restaurant_id, email, password_hash, enabled) VALUES (?, ?, ?, ?)",
                restaurantId, email, PASSWORDS.encode(password), enabled);
    }

    public static long insertRestaurant(JdbcTemplate jdbc, String name, String slug, String vatRate,
                                        String targetFoodCost) {
        return jdbc.queryForObject(
                "INSERT INTO restaurants (name, slug, vat_rate, target_food_cost) VALUES (?, ?, ?::numeric, ?::numeric) RETURNING id",
                Long.class, name, slug, vatRate, targetFoodCost);
    }
}
