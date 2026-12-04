package io.github.jossegonnza.pase.costing;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record DishLineForm(
        @NotNull Long componentId,
        @NotNull @Positive @Digits(integer = 7, fraction = 3) BigDecimal quantity,
        Boolean removable,
        Long substituteId,
        @Positive @Digits(integer = 7, fraction = 3) BigDecimal substituteQuantity) {
}
