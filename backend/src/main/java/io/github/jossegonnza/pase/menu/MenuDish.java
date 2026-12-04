package io.github.jossegonnza.pase.menu;

import io.github.jossegonnza.pase.costing.Allergen;
import io.github.jossegonnza.pase.costing.Dish;

import java.math.BigDecimal;
import java.util.List;

public record MenuDish(Long id, String name, BigDecimal price, List<Allergen> allergens, List<MenuLine> lines) {

    static MenuDish from(Dish dish) {
        List<MenuLine> lines = dish.getLines().stream().map(MenuLine::from).toList();
        return new MenuDish(dish.getId(), dish.getName(), dish.getSalePrice(), MenuLine.sorted(dish.allergens()), lines);
    }
}
