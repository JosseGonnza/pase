package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.math.MathContext;

public class Ingredient {

    private final String name;
    private final BaseUnit baseUnit;
    private final BigDecimal packCount;
    private final BigDecimal packSize;
    private final BigDecimal purchasePrice;
    private final BigDecimal yieldPercent;

    public Ingredient(String name, BaseUnit baseUnit, BigDecimal packCount, BigDecimal packSize,
                      BigDecimal purchasePrice, BigDecimal yieldPercent) {
        this.name = name;
        this.baseUnit = baseUnit;
        this.packCount = packCount;
        this.packSize = packSize;
        this.purchasePrice = purchasePrice;
        this.yieldPercent = yieldPercent;
    }

    public BigDecimal costPerBaseUnit() {
        BigDecimal usableQuantity = packCount.multiply(packSize).multiply(yieldPercent).movePointLeft(2);
        return purchasePrice.divide(usableQuantity, MathContext.DECIMAL64);
    }
}
