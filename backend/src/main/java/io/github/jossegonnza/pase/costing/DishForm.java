package io.github.jossegonnza.pase.costing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record DishForm(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 2000) String description,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal salePrice,
        @Positive @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal targetFoodCost,
        Long categoryId,
        @NotNull List<@NotNull @Valid DishLineForm> lines) {
}
