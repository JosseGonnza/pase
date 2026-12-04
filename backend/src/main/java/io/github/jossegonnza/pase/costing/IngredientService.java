package io.github.jossegonnza.pase.costing;

import io.github.jossegonnza.pase.restaurant.RestaurantRepository;
import io.github.jossegonnza.pase.tenancy.TenantContext;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IngredientService {

    private final IngredientRepository ingredients;
    private final ComponentRepository components;
    private final DishRepository dishes;
    private final RestaurantRepository restaurants;

    public IngredientService(IngredientRepository ingredients, ComponentRepository components,
                             DishRepository dishes, RestaurantRepository restaurants) {
        this.ingredients = ingredients;
        this.components = components;
        this.dishes = dishes;
        this.restaurants = restaurants;
    }

    @Transactional(readOnly = true)
    public List<IngredientSummary> list() {
        return ingredients.findByArchivedFalse(Sort.by("name")).stream().map(IngredientSummary::from).toList();
    }

    @Transactional
    public IngredientSummary create(IngredientForm request) {
        Ingredient ingredient = request.toIngredient();
        if (components.existsByNameIgnoreCase(ingredient.getName())) {
            throw new DuplicateNameException(ingredient.getName());
        }
        return IngredientSummary.from(ingredients.save(ingredient));
    }

    @Transactional
    public IngredientSummary update(long id, IngredientForm form) {
        Ingredient ingredient = find(id);
        if (components.existsByNameIgnoreCaseAndIdNot(form.name().strip(), id)) {
            throw new DuplicateNameException(form.name().strip());
        }
        form.applyTo(ingredient);
        return IngredientSummary.from(ingredient);
    }

    @Transactional
    public PriceChangeResult changePrice(long id, PriceChange change) {
        Ingredient ingredient = find(id);
        ingredient.changePurchasePrice(change.purchasePrice());
        RestaurantSettings settings = restaurants.findById(TenantContext.get()).orElseThrow().settings();
        List<DishImpact> affected = dishes.findAll(Sort.by("name")).stream()
                .filter(dish -> dish.uses(ingredient))
                .map(dish -> DishImpact.of(dish, settings))
                .toList();
        return new PriceChangeResult(IngredientSummary.from(ingredient), affected);
    }

    @Transactional
    public void archive(long id) {
        find(id).archive();
    }

    private Ingredient find(long id) {
        return ingredients.findById(id).orElseThrow(() -> new ComponentNotFoundException(id));
    }
}
