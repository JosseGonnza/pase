package io.github.jossegonnza.pase.costing;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "dish_lines")
public class DishLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "component_id")
    private Component component;

    private BigDecimal quantity;
    private boolean removable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "substitute_id")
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

    public Component getComponent() {
        return component;
    }

    public Optional<Component> getSubstitute() {
        return Optional.ofNullable(substitute);
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public Optional<BigDecimal> substituteQuantity() {
        return getSubstitute().map(sub -> substituteQuantity != null ? substituteQuantity : quantity);
    }

    public boolean uses(Component other) {
        return component.isSameAs(other) || component.contains(other);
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
        if (substitute == null && substituteQuantity != null) {
            throw new IllegalArgumentException("A substitute quantity needs a substitute");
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
