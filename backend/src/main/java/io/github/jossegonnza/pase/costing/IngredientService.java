package io.github.jossegonnza.pase.costing;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IngredientService {

    private final IngredientRepository ingredients;

    public IngredientService(IngredientRepository ingredients) {
        this.ingredients = ingredients;
    }

    @Transactional(readOnly = true)
    public List<IngredientSummary> list() {
        return ingredients.findAll(Sort.by("name")).stream().map(IngredientSummary::from).toList();
    }

    @Transactional
    public IngredientSummary create(NewIngredient request) {
        return IngredientSummary.from(ingredients.save(request.toIngredient()));
    }
}
