package io.github.jossegonnza.pase.restaurant;

import io.github.jossegonnza.pase.costing.RestaurantSettings;
import io.github.jossegonnza.pase.tenancy.TenantContext;
import org.springframework.stereotype.Component;

@Component
public class CurrentRestaurant {

    private final RestaurantRepository restaurants;

    public CurrentRestaurant(RestaurantRepository restaurants) {
        this.restaurants = restaurants;
    }

    public Restaurant get() {
        return restaurants.findById(TenantContext.get()).orElseThrow();
    }

    public RestaurantSettings settings() {
        return get().settings();
    }
}
