package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record DishView(Long id, String name, String description, Long categoryId, BigDecimal salePrice,
                       BigDecimal targetFoodCost, BigDecimal costPerPortion, BigDecimal foodCostPercent,
                       BigDecimal margin, boolean overTarget, boolean published, List<Allergen> allergens,
                       List<DishLineView> lines) {

    static DishView of(Dish dish, RestaurantSettings settings) {
        return new DishView(dish.getId(), dish.getName(), dish.getDescription().orElse(null),
                dish.getCategory() == null ? null : dish.getCategory().getId(), dish.getSalePrice(),
                dish.getTargetFoodCost().orElse(null),
                dish.costPerPortion().setScale(2, RoundingMode.HALF_UP),
                dish.foodCostPercent(settings).setScale(1, RoundingMode.HALF_UP),
                dish.margin(settings).setScale(2, RoundingMode.HALF_UP),
                dish.isOverTarget(settings), dish.isPublished(),
                dish.allergens().stream().sorted().toList(),
                dish.getLines().stream().map(DishLineView::from).toList());
    }
}
