package io.github.jossegonnza.pase.restaurant;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record SettingsForm(
        @NotNull @PositiveOrZero @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal vatRate,
        @NotNull @Positive @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal targetFoodCost) {
}
