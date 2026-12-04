package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class Ingredient extends Component {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private BigDecimal packCount;
    private BigDecimal packSize;
    private BigDecimal purchasePrice;
    private BigDecimal yieldPercent;
    private Set<Allergen> allergens = EnumSet.noneOf(Allergen.class);

    protected Ingredient() {
    }

    public Ingredient(String name, BaseUnit baseUnit, BigDecimal packCount, BigDecimal packSize,
                      BigDecimal purchasePrice, BigDecimal yieldPercent) {
        super(name, baseUnit);
        if (packCount.signum() <= 0 || packSize.signum() <= 0) {
            throw new IllegalArgumentException("Pack count and pack size must be greater than 0");
        }
        if (purchasePrice.signum() < 0) {
            throw new IllegalArgumentException("Purchase price cannot be negative");
        }
        if (yieldPercent.signum() <= 0 || yieldPercent.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("Yield must be greater than 0 and at most 100");
        }
        this.packCount = packCount;
        this.packSize = packSize;
        this.purchasePrice = purchasePrice;
        this.yieldPercent = yieldPercent;
    }

    @Override
    public BigDecimal costPerBaseUnit() {
        BigDecimal usableQuantity = packCount.multiply(packSize).multiply(yieldPercent).movePointLeft(2);
        return purchasePrice.divide(usableQuantity, MathContext.DECIMAL64);
    }

    @Override
    public boolean isRemovableByDefault() {
        return true;
    }

    public void addAllergen(Allergen allergen) {
        allergens.add(allergen);
    }

    @Override
    public Set<Allergen> allergens() {
        return Collections.unmodifiableSet(allergens);
    }
}
