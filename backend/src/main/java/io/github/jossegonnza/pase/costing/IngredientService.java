package io.github.jossegonnza.pase.costing;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IngredientService {

    private final IngredientRepository ingredients;
    private final ComponentRepository components;

    public IngredientService(IngredientRepository ingredients, ComponentRepository components) {
        this.ingredients = ingredients;
        this.components = components;
    }

    @Transactional(readOnly = true)
    public List<IngredientSummary> list() {
        return ingredients.findAll(Sort.by("name")).stream().map(IngredientSummary::from).toList();
    }

    @Transactional
    public IngredientSummary create(NewIngredient request) {
        Ingredient ingredient = request.toIngredient();
        if (components.existsByNameIgnoreCase(ingredient.getName())) {
            throw new DuplicateNameException(ingredient.getName());
        }
        return IngredientSummary.from(ingredients.save(ingredient));
    }
}
