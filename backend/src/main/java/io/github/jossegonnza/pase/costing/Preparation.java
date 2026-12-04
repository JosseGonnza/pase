package io.github.jossegonnza.pase.costing;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "preparations")
@DiscriminatorValue("PREPARATION")
public class Preparation extends Component {

    private BigDecimal yieldQuantity;
    private String method;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "preparation_id", nullable = false)
    @OrderColumn(name = "position")
    private List<PreparationLine> lines = new ArrayList<>();

    protected Preparation() {
    }

    public Preparation(String name, BaseUnit baseUnit, BigDecimal yieldQuantity) {
        super(name, baseUnit);
        if (baseUnit == BaseUnit.UNIT) {
            throw new IllegalArgumentException("A preparation is measured in grams or millilitres");
        }
        changeYield(yieldQuantity);
    }

    public void changeYield(BigDecimal yieldQuantity) {
        if (yieldQuantity.signum() <= 0) {
            throw new IllegalArgumentException("Yield quantity must be greater than 0");
        }
        this.yieldQuantity = yieldQuantity;
    }

    public BigDecimal getYieldQuantity() {
        return yieldQuantity;
    }

    public void describeMethod(String method) {
        this.method = method;
    }

    public Optional<String> getMethod() {
        return Optional.ofNullable(method);
    }

    public void addLine(Component component, BigDecimal quantity) {
        lines.add(newLine(component, quantity));
    }

    public void replaceLines(List<RecipeLine> recipe) {
        List<PreparationLine> replaced = new ArrayList<>();
        for (RecipeLine wanted : recipe) {
            if (replaced.stream().anyMatch(line -> line.getComponent().isSameAs(wanted.component()))) {
                throw new IllegalArgumentException("A component can appear only once in a recipe");
            }
            PreparationLine line = lines.stream()
                    .filter(existing -> existing.getComponent().isSameAs(wanted.component()))
                    .findFirst()
                    .orElseGet(() -> newLine(wanted.component(), wanted.quantity()));
            line.changeQuantity(wanted.quantity());
            replaced.add(line);
        }
        lines.clear();
        lines.addAll(replaced);
    }

    public List<PreparationLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    private PreparationLine newLine(Component component, BigDecimal quantity) {
        if (component.isSameAs(this) || component.contains(this)) {
            throw new IllegalArgumentException("A preparation cannot contain itself");
        }
        return new PreparationLine(component, quantity);
    }

    @Override
    public ComponentType type() {
        return ComponentType.PREPARATION;
    }

    @Override
    public BigDecimal costPerBaseUnit() {
        BigDecimal linesCost = lines.stream()
                .map(PreparationLine::cost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return linesCost.divide(yieldQuantity, MathContext.DECIMAL64);
    }

    @Override
    public boolean isRemovableByDefault() {
        return false;
    }

    @Override
    public boolean contains(Component other) {
        return lines.stream().anyMatch(line -> line.contains(other));
    }

    @Override
    public Set<Allergen> allergens() {
        Set<Allergen> allergens = EnumSet.noneOf(Allergen.class);
        lines.forEach(line -> allergens.addAll(line.allergens()));
        return Collections.unmodifiableSet(allergens);
    }
}
