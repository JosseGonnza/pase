package io.github.jossegonnza.pase.costing;

public class Category {

    private Long id;
    private Long restaurantId;
    private String name;

    protected Category() {
    }

    public Category(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
