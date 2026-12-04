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

    @Transactional
    public DishView update(long id, DishForm form) {
        Dish dish = find(id);
        dish.rename(form.name().strip());
        dish.changeSalePrice(form.salePrice());
        fill(dish, form);
        return DishView.of(dish, restaurant.settings());
    }

    @Transactional
    public DishView publish(long id, Publication publication) {
        Dish dish = find(id);
        if (publication.published()) {
            dish.publish();
        } else {
            dish.unpublish();
        }
        return DishView.of(dish, restaurant.settings());
    }

    @Transactional
    public void archive(long id) {
        find(id).archive();
    }

    private Dish find(long id) {
        return dishes.findById(id).orElseThrow(() -> new DishNotFoundException(id));
    }

    private void fill(Dish dish, DishForm form) {
        dish.describe(form.description());
        dish.setTargetFoodCost(form.targetFoodCost());
        dish.setCategory(form.categoryId() == null ? null : category(form.categoryId()));
        dish.replaceLines(form.lines().stream()
                .map(line -> new DishRecipeLine(component(line.componentId()), line.quantity(), line.removable(),
                        line.substituteId() == null ? null : component(line.substituteId()),
                        line.substituteQuantity()))
                .toList());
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
