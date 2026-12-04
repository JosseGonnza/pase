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
        Category category = new Category(form.name().strip());
        category.moveTo((int) categories.count());
        return CategoryView.from(categories.save(category));
    }
}
