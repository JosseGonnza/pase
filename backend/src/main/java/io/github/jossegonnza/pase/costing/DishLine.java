package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;

public class DishLine {

    private final Component component;
    private final BigDecimal quantity;
    private boolean removable;

    public DishLine(Component component, BigDecimal quantity) {
        if (quantity.signum() <= 0) {
            throw new IllegalArgumentException("Line quantity must be greater than 0");
        }
        this.component = component;
        this.quantity = quantity;
        this.removable = component.isRemovableByDefault();
    }

    public BigDecimal cost() {
        return component.costPerBaseUnit().multiply(quantity);
    }

    public void setRemovable(boolean removable) {
        this.removable = removable;
    }

    public boolean isRemovable() {
        return removable;
    }
}
