package io.github.jossegonnza.pase.costing;

public record CategoryView(Long id, String name) {

    static CategoryView from(Category category) {
        return new CategoryView(category.getId(), category.getName());
    }
}
