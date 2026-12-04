package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.util.List;

public record ComponentOption(Long id, String name, ComponentType type, String emoji, BaseUnit baseUnit,
                              BigDecimal costPerBaseUnit, List<Allergen> allergens) {

    static ComponentOption from(Component component) {
        return new ComponentOption(component.getId(), component.getName(), component.type(),
                component.getEmoji().orElse(null), component.getBaseUnit(), component.costPerBaseUnit(),
                component.allergens().stream().sorted().toList());
    }
}
