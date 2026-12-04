package io.github.jossegonnza.pase.costing;

import java.util.List;

public record PriceChangeResult(IngredientSummary ingredient, List<DishImpact> dishes) {
}
