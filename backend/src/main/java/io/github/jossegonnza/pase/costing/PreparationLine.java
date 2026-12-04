package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.util.Set;

public class PreparationLine {

    private Component component;
    private BigDecimal quantity;

    protected PreparationLine() {
    }

    public PreparationLine(Component component, BigDecimal quantity) {
        if (quantity.signum() <= 0) {
            throw new IllegalArgumentException("Line quantity must be greater than 0");
        }
        this.component = component;
        this.quantity = quantity;
    }

    public BigDecimal cost() {
        return component.costPerBaseUnit().multiply(quantity);
    }

    public boolean contains(Component other) {
        return component == other || component.contains(other);
    }

    public Set<Allergen> allergens() {
        return component.allergens();
    }
}
