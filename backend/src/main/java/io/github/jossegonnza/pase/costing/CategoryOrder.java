package io.github.jossegonnza.pase.costing;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CategoryOrder(@NotNull List<@NotNull Long> categoryIds) {
}
