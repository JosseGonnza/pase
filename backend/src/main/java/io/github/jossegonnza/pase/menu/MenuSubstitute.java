package io.github.jossegonnza.pase.menu;

import io.github.jossegonnza.pase.costing.Allergen;

import java.util.List;

public record MenuSubstitute(String name, List<Allergen> allergens) {
}
