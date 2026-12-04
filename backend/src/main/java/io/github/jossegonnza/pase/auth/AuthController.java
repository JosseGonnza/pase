package io.github.jossegonnza.pase.auth;

import io.github.jossegonnza.pase.restaurant.Restaurant;
import io.github.jossegonnza.pase.restaurant.RestaurantRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RestaurantRepository restaurants;

    public AuthController(RestaurantRepository restaurants) {
        this.restaurants = restaurants;
    }

    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf(CsrfToken token) {
        token.getToken();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public CurrentUser me(@AuthenticationPrincipal RestaurantUser user) {
        String restaurant = restaurants.findById(user.getRestaurantId()).map(Restaurant::getName).orElseThrow();
        return new CurrentUser(user.getUsername(), restaurant);
    }
}
