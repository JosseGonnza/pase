package io.github.jossegonnza.pase.costing;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "ingredients")
@DiscriminatorValue("INGREDIENT")
public class Ingredient extends Component {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private String purchaseFormat;
    private BigDecimal packCount;
    private BigDecimal packSize;
    private BigDecimal purchasePrice;
    private BigDecimal yieldPercent;
    private String emoji;

    @ElementCollection
    @CollectionTable(name = "ingredient_allergens", joinColumns = @JoinColumn(name = "ingredient_id"))
    @Column(name = "allergen")
    @Enumerated(EnumType.STRING)
    private Set<Allergen> allergens = EnumSet.noneOf(Allergen.class);

    protected Ingredient() {
    }

    public Ingredient(String name, BaseUnit baseUnit, BigDecimal packCount, BigDecimal packSize,
                      BigDecimal purchasePrice, BigDecimal yieldPercent) {
        super(name, baseUnit);
        changePack(packCount, packSize);
        changePurchasePrice(purchasePrice);
        changeYield(yieldPercent);
    }

    @Override
    public ComponentType type() {
        return ComponentType.INGREDIENT;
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

    public Optional<String> getPurchaseFormat() {
        return Optional.ofNullable(purchaseFormat);
    }

    public void describePurchaseFormat(String purchaseFormat) {
        this.purchaseFormat = purchaseFormat;
    }

    public BigDecimal getPackCount() {
        return packCount;
    }

    public BigDecimal getPackSize() {
        return packSize;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public BigDecimal getYieldPercent() {
        return yieldPercent;
    }

    public void changePack(BigDecimal packCount, BigDecimal packSize) {
        if (packCount.signum() <= 0 || packSize.signum() <= 0) {
            throw new IllegalArgumentException("Pack count and pack size must be greater than 0");
        }
        this.packCount = packCount;
        this.packSize = packSize;
    }

    public void changeYield(BigDecimal yieldPercent) {
        if (yieldPercent.signum() <= 0 || yieldPercent.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("Yield must be greater than 0 and at most 100");
        }
        this.yieldPercent = yieldPercent;
    }

    public void changePurchasePrice(BigDecimal purchasePrice) {
        requireNonNegative(purchasePrice);
        this.purchasePrice = purchasePrice;
    }

    private static void requireNonNegative(BigDecimal purchasePrice) {
        if (purchasePrice.signum() < 0) {
            throw new IllegalArgumentException("Purchase price cannot be negative");
        }
    }

    public void chooseEmoji(String emoji) {
        if (!EmojiFamily.isAllowed(emoji)) {
            throw new IllegalArgumentException("Choose an emoji from the list");
        }
        this.emoji = emoji;
    }

    public void removeEmoji() {
        this.emoji = null;
    }

    @Override
    public Optional<String> getEmoji() {
        return Optional.ofNullable(emoji);
    }

    public void addAllergen(Allergen allergen) {
        allergens.add(allergen);
    }

    public void replaceAllergens(Set<Allergen> newAllergens) {
        allergens.clear();
        allergens.addAll(newAllergens);
    }

    @Override
    public Set<Allergen> allergens() {
        return Collections.unmodifiableSet(allergens);
    }
}
