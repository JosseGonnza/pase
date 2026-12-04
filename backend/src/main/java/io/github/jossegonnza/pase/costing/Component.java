package io.github.jossegonnza.pase.costing;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import org.hibernate.annotations.TenantId;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "components")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type")
public abstract class Component {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @TenantId
    private Long restaurantId;

    private String name;

    @Enumerated(EnumType.STRING)
    private BaseUnit baseUnit;

    private boolean archived;

    protected Component() {
    }

    protected Component(String name, BaseUnit baseUnit) {
        this.name = name;
        this.baseUnit = baseUnit;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void rename(String name) {
        this.name = name;
    }

    public BaseUnit getBaseUnit() {
        return baseUnit;
    }

    public Optional<String> getEmoji() {
        return Optional.empty();
    }

    public void archive() {
        archived = true;
    }

    public boolean isArchived() {
        return archived;
    }

    public boolean isSameAs(Component other) {
        return this == other || (id != null && id.equals(other.getId()));
    }

    public abstract ComponentType type();

    public abstract BigDecimal costPerBaseUnit();

    public abstract Set<Allergen> allergens();

    public abstract boolean isRemovableByDefault();

    public boolean contains(Component other) {
        return false;
    }
}
