package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;

public record RestaurantSettings(BigDecimal vatRate, BigDecimal targetFoodCost) {
}
