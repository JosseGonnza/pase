package io.github.jossegonnza.pase.costing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record SubstituteView(Long componentId, String name, BigDecimal quantity, BigDecimal cost,
                             List<Allergen> allergens) {

    static SubstituteView from(DishLine line) {
        return line.getSubstitute()
                .map(substitute -> new SubstituteView(substitute.getId(), substitute.getName(),
                        line.substituteQuantity().orElseThrow(),
                        line.substituteCost().orElseThrow().setScale(2, RoundingMode.HALF_UP),
                        line.substituteAllergens().stream().sorted().toList()))
                .orElse(null);
    }
}
