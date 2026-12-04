package io.github.jossegonnza.pase.restaurant;

import java.math.BigDecimal;

public record RestaurantView(String name, String slug, BigDecimal vatRate, BigDecimal targetFoodCost) {

    static RestaurantView from(Restaurant restaurant) {
        return new RestaurantView(restaurant.getName(), restaurant.getSlug(), restaurant.settings().vatRate(),
                restaurant.settings().targetFoodCost());
    }
}
