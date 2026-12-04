package io.github.jossegonnza.pase.costing;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categories;
    private final DishRepository dishes;

    public CategoryService(CategoryRepository categories, DishRepository dishes) {
        this.categories = categories;
        this.dishes = dishes;
    }

    @Transactional(readOnly = true)
    public List<CategoryView> list() {
        return categories.findAllByOrderByPositionAscIdAsc().stream().map(CategoryView::from).toList();
    }

    @Transactional
    public CategoryView create(CategoryForm form) {
        String name = form.name().strip();
        if (categories.existsByNameIgnoreCase(name)) {
            throw new CategoryNameTakenException(name);
        }
        Category category = new Category(name);
        category.moveTo((int) categories.count());
        return CategoryView.from(categories.save(category));
    }

    @Transactional
    public CategoryView rename(long id, CategoryForm form) {
        Category category = find(id);
        String name = form.name().strip();
        if (categories.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new CategoryNameTakenException(name);
        }
        category.rename(name);
        return CategoryView.from(category);
    }

    @Transactional
    public List<CategoryView> reorder(CategoryOrder order) {
        List<Category> all = categories.findAll();
        List<Long> wanted = order.categoryIds();
        boolean sameCategories = wanted.size() == all.size()
                && new HashSet<>(wanted).equals(new HashSet<>(all.stream().map(Category::getId).toList()));
        if (!sameCategories) {
            throw new IllegalArgumentException("Send every category of the menu exactly once");
        }
        all.forEach(category -> category.moveTo(wanted.indexOf(category.getId())));
        return list();
    }

    @Transactional
    public void delete(long id) {
        Category category = find(id);
        dishes.findByCategory(category).forEach(dish -> dish.setCategory(null));
        categories.delete(category);
    }

    Category find(long id) {
        return categories.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }
}
