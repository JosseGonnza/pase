package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

public class DishLine {

    private Component component;
    private BigDecimal quantity;
    private boolean removable;
    private Component substitute;
    private BigDecimal substituteQuantity;

    protected DishLine() {
    }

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
        if (removable && !component.isRemovableByDefault()) {
            throw new IllegalArgumentException("A preparation cannot be removed from a dish");
        }
        this.removable = removable;
    }

    public boolean isRemovable() {
        return removable;
    }

    public void setSubstitute(Component substitute, BigDecimal substituteQuantity) {
        if (substitute != null && substitute.isSameAs(component)) {
            throw new IllegalArgumentException("A substitute must be a different component");
        }
        if (substituteQuantity != null && substituteQuantity.signum() <= 0) {
            throw new IllegalArgumentException("Substitute quantity must be greater than 0");
        }
        this.substitute = substitute;
        this.substituteQuantity = substituteQuantity;
    }

    public Set<Allergen> allergens() {
        return component.allergens();
    }

    public Set<Allergen> substituteAllergens() {
        return substitute != null ? substitute.allergens() : Set.of();
    }

    public Optional<BigDecimal> substituteCost() {
        return Optional.ofNullable(substitute)
                .map(sub -> sub.costPerBaseUnit().multiply(substituteQuantity != null ? substituteQuantity : quantity));
    }
}
