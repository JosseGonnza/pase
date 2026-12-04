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
import java.util.Set;

@Entity
@Table(name = "preparation_lines")
public class PreparationLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "component_id")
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

    public Component getComponent() {
        return component;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    void changeQuantity(BigDecimal quantity) {
        if (quantity.signum() <= 0) {
            throw new IllegalArgumentException("Line quantity must be greater than 0");
        }
        this.quantity = quantity;
    }

    public BigDecimal cost() {
        return component.costPerBaseUnit().multiply(quantity);
    }

    public boolean contains(Component other) {
        return component.isSameAs(other) || component.contains(other);
    }

    public Set<Allergen> allergens() {
        return component.allergens();
    }
}
