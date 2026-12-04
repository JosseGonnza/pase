package io.github.jossegonnza.pase.menu;

import io.github.jossegonnza.pase.costing.Category;
import io.github.jossegonnza.pase.costing.Dish;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record PublicMenu(String restaurant, List<MenuSection> sections) {

    static PublicMenu of(String restaurant, List<Dish> publishedDishes) {
        Map<Long, Category> categoriesById = new HashMap<>();
        Map<Long, List<MenuDish>> dishesByCategoryId = new HashMap<>();
        List<MenuDish> uncategorized = new ArrayList<>();
        for (Dish dish : publishedDishes) {
            Category category = dish.getCategory();
            if (category == null) {
                uncategorized.add(MenuDish.from(dish));
                continue;
            }
            categoriesById.putIfAbsent(category.getId(), category);
            dishesByCategoryId.computeIfAbsent(category.getId(), id -> new ArrayList<>()).add(MenuDish.from(dish));
        }
        List<MenuSection> sections = new ArrayList<>(categoriesById.values().stream()
                .sorted(Comparator.comparingInt(Category::getPosition).thenComparing(Category::getId))
                .map(category -> new MenuSection(category.getName(), dishesByCategoryId.get(category.getId())))
                .toList());
        if (!uncategorized.isEmpty()) {
            sections.add(new MenuSection(null, uncategorized));
        }
        return new PublicMenu(restaurant, sections);
    }
}
