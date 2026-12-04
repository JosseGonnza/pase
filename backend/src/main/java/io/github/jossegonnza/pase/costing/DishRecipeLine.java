package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;

public record DishRecipeLine(Component component, BigDecimal quantity, Boolean removable, Component substitute,
                             BigDecimal substituteQuantity) {
}
