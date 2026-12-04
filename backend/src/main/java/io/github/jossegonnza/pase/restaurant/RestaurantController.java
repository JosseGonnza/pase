package io.github.jossegonnza.pase.restaurant;

import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/restaurant")
public class RestaurantController {

    private final CurrentRestaurant restaurant;

    public RestaurantController(CurrentRestaurant restaurant) {
        this.restaurant = restaurant;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public RestaurantView show() {
        return RestaurantView.from(restaurant.get());
    }

    @PutMapping("/settings")
    @Transactional
    public RestaurantView changeSettings(@Valid @RequestBody SettingsForm form) {
        Restaurant current = restaurant.get();
        current.changeSettings(form.vatRate(), form.targetFoodCost());
        return RestaurantView.from(current);
    }
}
