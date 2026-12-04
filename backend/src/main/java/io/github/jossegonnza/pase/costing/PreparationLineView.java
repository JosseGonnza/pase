package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;

public record PreparationLineView(Long componentId, String name, ComponentType type, BaseUnit baseUnit,
                                  BigDecimal quantity, BigDecimal cost) {

    static PreparationLineView from(PreparationLine line) {
        Component component = line.getComponent();
        return new PreparationLineView(component.getId(), component.getName(), component.type(),
                component.getBaseUnit(), line.getQuantity(), line.cost());
    }
}
