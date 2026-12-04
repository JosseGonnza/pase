package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;

public abstract class Component {

    private final String name;
    private final BaseUnit baseUnit;

    protected Component(String name, BaseUnit baseUnit) {
        this.name = name;
        this.baseUnit = baseUnit;
    }

    public abstract BigDecimal costPerBaseUnit();
}
