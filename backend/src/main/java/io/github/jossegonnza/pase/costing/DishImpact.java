package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record DishImpact(Long id, String name, BigDecimal costPerPortion, BigDecimal foodCostPercent,
                         boolean overTarget) {

    static DishImpact of(Dish dish, RestaurantSettings settings) {
        return new DishImpact(dish.getId(), dish.getName(),
                dish.costPerPortion().setScale(2, RoundingMode.HALF_UP),
                dish.foodCostPercent(settings).setScale(1, RoundingMode.HALF_UP),
                dish.isOverTarget(settings));
    }
}
