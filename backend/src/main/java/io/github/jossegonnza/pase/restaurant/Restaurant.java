package io.github.jossegonnza.pase.restaurant;

import io.github.jossegonnza.pase.costing.RestaurantSettings;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String slug;
    private BigDecimal vatRate;
    private BigDecimal targetFoodCost;

    protected Restaurant() {
    }

    public Restaurant(String name, String slug, BigDecimal vatRate, BigDecimal targetFoodCost) {
        this.name = name;
        this.slug = slug;
        this.vatRate = vatRate;
        this.targetFoodCost = targetFoodCost;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public RestaurantSettings settings() {
        return new RestaurantSettings(vatRate, targetFoodCost);
    }

    public String getSlug() {
        return slug;
    }

    public void changeSettings(BigDecimal vatRate, BigDecimal targetFoodCost) {
        this.vatRate = vatRate;
        this.targetFoodCost = targetFoodCost;
    }
}
