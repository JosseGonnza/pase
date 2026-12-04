package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record DishSummary(Long id, String name, String category, BigDecimal salePrice, BigDecimal costPerPortion,
                          BigDecimal foodCostPercent, BigDecimal margin, BigDecimal targetFoodCost,
                          boolean overTarget, boolean published) {

    static DishSummary of(Dish dish, RestaurantSettings settings) {
        return new DishSummary(dish.getId(), dish.getName(),
                dish.getCategory() == null ? null : dish.getCategory().getName(), dish.getSalePrice(),
                dish.costPerPortion().setScale(2, RoundingMode.HALF_UP),
                dish.foodCostPercent(settings).setScale(1, RoundingMode.HALF_UP),
                dish.margin(settings).setScale(2, RoundingMode.HALF_UP),
                dish.getTargetFoodCost().orElse(settings.targetFoodCost()),
                dish.isOverTarget(settings), dish.isPublished());
    }
}
