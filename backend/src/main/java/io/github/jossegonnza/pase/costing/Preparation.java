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
import java.util.Set;

@Entity
@Table(name = "preparations")
@DiscriminatorValue("PREPARATION")
public class Preparation extends Component {

    private BigDecimal yieldQuantity;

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
        if (yieldQuantity.signum() <= 0) {
            throw new IllegalArgumentException("Yield quantity must be greater than 0");
        }
        this.yieldQuantity = yieldQuantity;
    }

    public void addLine(Component component, BigDecimal quantity) {
        if (component.isSameAs(this) || component.contains(this)) {
            throw new IllegalArgumentException("A preparation cannot contain itself");
        }
        lines.add(new PreparationLine(component, quantity));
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
