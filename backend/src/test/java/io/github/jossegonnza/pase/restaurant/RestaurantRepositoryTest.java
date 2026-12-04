package io.github.jossegonnza.pase.restaurant;

import io.github.jossegonnza.pase.support.PersistenceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class RestaurantRepositoryTest extends PersistenceTest {

    @Autowired
    private RestaurantRepository restaurants;

    @Test
    void findsARestaurantBySlugWithItsSettings() {
        insertRestaurant("Brunch Club", "brunch-club", "10", "28");

        Restaurant restaurant = restaurants.findBySlug("brunch-club").orElseThrow();

        assertThat(restaurant.settings().vatRate()).isEqualByComparingTo(new BigDecimal("10"));
        assertThat(restaurant.settings().targetFoodCost()).isEqualByComparingTo(new BigDecimal("28"));
    }
}
