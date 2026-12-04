package io.github.jossegonnza.pase.menu;

import io.github.jossegonnza.pase.costing.Allergen;
import io.github.jossegonnza.pase.costing.DishLine;

import java.util.List;
import java.util.Set;

public record MenuLine(String name, boolean removable, List<Allergen> allergens, MenuSubstitute substitute) {

    static MenuLine from(DishLine line) {
        MenuSubstitute substitute = line.getSubstitute()
                .map(component -> new MenuSubstitute(component.getName(), sorted(line.substituteAllergens())))
                .orElse(null);
        return new MenuLine(line.getComponent().getName(), line.isRemovable(), sorted(line.allergens()), substitute);
    }

    static List<Allergen> sorted(Set<Allergen> allergens) {
        return allergens.stream().sorted().toList();
    }
}
