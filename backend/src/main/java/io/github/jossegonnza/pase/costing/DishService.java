package io.github.jossegonnza.pase.costing;

import io.github.jossegonnza.pase.restaurant.CurrentRestaurant;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DishService {

    private final DishRepository dishes;
    private final ComponentRepository components;
    private final CategoryRepository categories;
    private final CurrentRestaurant restaurant;

    public DishService(DishRepository dishes, ComponentRepository components, CategoryRepository categories,
                       CurrentRestaurant restaurant) {
        this.dishes = dishes;
        this.components = components;
        this.categories = categories;
        this.restaurant = restaurant;
    }

    @Transactional(readOnly = true)
    public List<DishSummary> list() {
        RestaurantSettings settings = restaurant.settings();
        return dishes.findByArchivedFalse(Sort.by("name")).stream()
                .map(dish -> DishSummary.of(dish, settings))
                .toList();
    }

    @Transactional(readOnly = true)
    public DishView show(long id) {
        return DishView.of(find(id), restaurant.settings());
    }

    @Transactional
    public DishView create(DishForm form) {
        Dish dish = new Dish(form.name().strip(), form.salePrice());
        fill(dish, form);
        return DishView.of(dishes.save(dish), restaurant.settings());
    }

    private Dish find(long id) {
        return dishes.findById(id).orElseThrow(() -> new DishNotFoundException(id));
    }

    private void fill(Dish dish, DishForm form) {
        dish.describe(form.description());
        dish.setTargetFoodCost(form.targetFoodCost());
        dish.setCategory(form.categoryId() == null ? null : category(form.categoryId()));
        for (DishLineForm wanted : form.lines()) {
            DishLine line = dish.addLine(component(wanted.componentId()), wanted.quantity());
            if (wanted.removable() != null) {
                line.setRemovable(wanted.removable());
            }
            line.setSubstitute(wanted.substituteId() == null ? null : component(wanted.substituteId()),
                    wanted.substituteQuantity());
        }
    }

    private Component component(long id) {
        return components.findById(id).orElseThrow(() ->
                new IllegalArgumentException("There is no ingredient or preparation with id " + id));
    }

    private Category category(long id) {
        return categories.findById(id).orElseThrow(() ->
                new IllegalArgumentException("There is no category with id " + id));
    }
}
