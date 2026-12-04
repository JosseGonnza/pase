package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.util.Set;

public abstract class Component {

    private Long id;
    private String name;
    private BaseUnit baseUnit;

    protected Component() {
    }

    protected Component(String name, BaseUnit baseUnit) {
        this.name = name;
        this.baseUnit = baseUnit;
    }

    public Long getId() {
        return id;
    }

    public abstract BigDecimal costPerBaseUnit();

    public abstract Set<Allergen> allergens();

    public abstract boolean isRemovableByDefault();

    public boolean contains(Component other) {
        return false;
    }
}
