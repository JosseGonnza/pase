package io.github.jossegonnza.pase.auth;

import org.springframework.security.core.userdetails.User;

import java.util.List;

public class RestaurantUser extends User {

    private final long restaurantId;

    public RestaurantUser(String email, String passwordHash, boolean enabled, long restaurantId) {
        super(email, passwordHash, enabled, true, true, true, List.of());
        this.restaurantId = restaurantId;
    }

    public long getRestaurantId() {
        return restaurantId;
    }
}
