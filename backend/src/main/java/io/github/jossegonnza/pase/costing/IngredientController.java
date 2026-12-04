package io.github.jossegonnza.pase.costing;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    private final IngredientService ingredients;

    public IngredientController(IngredientService ingredients) {
        this.ingredients = ingredients;
    }

    @GetMapping
    public List<IngredientSummary> list() {
        return ingredients.list();
    }

    @GetMapping("/emojis")
    public List<EmojiFamilyView> emojis() {
        return EmojiFamilyView.all();
    }
}
