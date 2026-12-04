package io.github.jossegonnza.pase.costing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record PreparationForm(
        @NotBlank @Size(max = 120) String name,
        @NotNull BaseUnit baseUnit,
        @NotNull @Positive @Digits(integer = 7, fraction = 3) BigDecimal yieldQuantity,
        String method,
        @NotNull List<@NotNull @Valid LineForm> lines) {
}
