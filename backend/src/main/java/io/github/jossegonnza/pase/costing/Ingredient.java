package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;

public class Ingredient {

    private final String name;
    private final BaseUnit baseUnit;
    private final BigDecimal packCount;
    private final BigDecimal packSize;
    private final BigDecimal purchasePrice;

    public Ingredient(String name, BaseUnit baseUnit, BigDecimal packCount, BigDecimal packSize,
                      BigDecimal purchasePrice) {
        this.name = name;
        this.baseUnit = baseUnit;
        this.packCount = packCount;
        this.packSize = packSize;
        this.purchasePrice = purchasePrice;
    }

    public BigDecimal costPerBaseUnit() {
        return BigDecimal.ZERO;
    }
}
