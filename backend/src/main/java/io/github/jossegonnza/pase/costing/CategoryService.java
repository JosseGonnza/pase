package io.github.jossegonnza.pase.costing;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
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
        category.rename(form.name().strip());
        return CategoryView.from(category);
    }

    Category find(long id) {
        return categories.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }
}
