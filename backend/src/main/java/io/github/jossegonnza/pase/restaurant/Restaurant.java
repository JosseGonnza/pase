package io.github.jossegonnza.pase.restaurant;

import io.github.jossegonnza.pase.costing.RestaurantSettings;

import java.math.BigDecimal;

public class Restaurant {

    private Long id;
    private String name;
    private String slug;
    private BigDecimal vatRate;
    private BigDecimal targetFoodCost;

    protected Restaurant() {
    }

    public Long getId() {
        return id;
    }

    public RestaurantSettings settings() {
        return null;
    }
}
