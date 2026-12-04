package io.github.jossegonnza.pase.costing;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.TenantId;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "dishes")
public class Dish {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @TenantId
    private Long restaurantId;

    private String name;
    private String description;
    private BigDecimal salePrice;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "dish_id", nullable = false)
    @OrderColumn(name = "position")
    private List<DishLine> lines = new ArrayList<>();

    private BigDecimal targetFoodCost;
    private boolean published;
    private boolean archived;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    protected Dish() {
    }

    public Dish(String name, BigDecimal salePrice) {
        this.name = name;
        changeSalePrice(salePrice);
    }

    public void rename(String name) {
        this.name = name;
    }

    public void changeSalePrice(BigDecimal salePrice) {
        if (salePrice.signum() <= 0) {
            throw new IllegalArgumentException("Sale price must be greater than 0");
        }
        this.salePrice = salePrice;
    }

    public void describe(String description) {
        this.description = description;
    }

    public Optional<String> getDescription() {
        return Optional.ofNullable(description);
    }

    public String getName() {
        return name;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Optional<BigDecimal> getTargetFoodCost() {
        return Optional.ofNullable(targetFoodCost);
    }

    public void setTargetFoodCost(BigDecimal targetFoodCost) {
        if (targetFoodCost != null && (targetFoodCost.signum() <= 0 || targetFoodCost.compareTo(HUNDRED) > 0)) {
            throw new IllegalArgumentException("Target food cost must be greater than 0 and at most 100");
        }
        this.targetFoodCost = targetFoodCost;
    }

    public Long getId() {
        return id;
    }

    public DishLine addLine(Component component, BigDecimal quantity) {
        DishLine line = new DishLine(component, quantity);
        lines.add(line);
        return line;
    }

    public void clearLines() {
        replaceLines(List.of());
    }

    public void replaceLines(List<DishRecipeLine> recipe) {
        lines.clear();
        for (DishRecipeLine wanted : recipe) {
            DishLine line = addLine(wanted.component(), wanted.quantity());
            if (wanted.removable() != null) {
                line.setRemovable(wanted.removable());
            }
            line.setSubstitute(wanted.substitute(), wanted.substituteQuantity());
        }
        if (lines.isEmpty()) {
            unpublish();
        }
    }

    public void publish() {
        if (lines.isEmpty()) {
            throw new IllegalStateException("A dish without lines cannot be published");
        }
        published = true;
    }

    public void unpublish() {
        published = false;
    }

    public void archive() {
        archived = true;
        unpublish();
    }

    public boolean isArchived() {
        return archived;
    }

    public boolean isPublished() {
        return published;
    }

    public List<DishLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public boolean uses(Component component) {
        return lines.stream().anyMatch(line -> line.uses(component));
    }

    public BigDecimal costPerPortion() {
        return lines.stream()
                .map(DishLine::cost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Set<Allergen> allergens() {
        Set<Allergen> allergens = EnumSet.noneOf(Allergen.class);
        lines.forEach(line -> allergens.addAll(line.allergens()));
        return Collections.unmodifiableSet(allergens);
    }

    public BigDecimal netPrice(RestaurantSettings settings) {
        BigDecimal vatMultiplier = BigDecimal.ONE.add(settings.vatRate().movePointLeft(2));
        return salePrice.divide(vatMultiplier, MathContext.DECIMAL64);
    }

    public BigDecimal foodCostPercent(RestaurantSettings settings) {
        return costPerPortion().movePointRight(2).divide(netPrice(settings), MathContext.DECIMAL64);
    }

    public BigDecimal margin(RestaurantSettings settings) {
        return netPrice(settings).subtract(costPerPortion());
    }

    public boolean isOverTarget(RestaurantSettings settings) {
        BigDecimal target = targetFoodCost != null ? targetFoodCost : settings.targetFoodCost();
        return foodCostPercent(settings).compareTo(target) > 0;
    }
}
