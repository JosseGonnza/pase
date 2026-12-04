package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record DishLineView(Long componentId, String name, ComponentType type, BaseUnit baseUnit, BigDecimal quantity,
                           BigDecimal cost, boolean removable, List<Allergen> allergens, SubstituteView substitute) {

    static DishLineView from(DishLine line) {
        Component component = line.getComponent();
        return new DishLineView(component.getId(), component.getName(), component.type(), component.getBaseUnit(),
                line.getQuantity(), line.cost().setScale(2, RoundingMode.HALF_UP), line.isRemovable(),
                line.allergens().stream().sorted().toList(), SubstituteView.from(line));
    }
}
