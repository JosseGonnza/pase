package io.github.jossegonnza.pase.menu;

import io.github.jossegonnza.pase.costing.DishRepository;
import io.github.jossegonnza.pase.restaurant.Restaurant;
import io.github.jossegonnza.pase.restaurant.RestaurantNotFoundException;
import io.github.jossegonnza.pase.restaurant.RestaurantRepository;
import io.github.jossegonnza.pase.tenancy.TenantScope;
import org.springframework.stereotype.Service;

@Service
public class PublicMenuService {

    private final RestaurantRepository restaurants;
    private final DishRepository dishes;
    private final TenantScope tenantScope;

    public PublicMenuService(RestaurantRepository restaurants, DishRepository dishes, TenantScope tenantScope) {
        this.restaurants = restaurants;
        this.dishes = dishes;
        this.tenantScope = tenantScope;
    }

    public PublicMenu menuOf(String slug) {
        Restaurant restaurant = restaurants.findBySlug(slug).orElseThrow(() -> new RestaurantNotFoundException(slug));
        return tenantScope.inRestaurant(restaurant.getId(),
                () -> PublicMenu.of(restaurant.getName(), dishes.findByPublishedTrueOrderByIdAsc()));
    }
}
