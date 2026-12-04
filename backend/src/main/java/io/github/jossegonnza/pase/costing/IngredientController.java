package io.github.jossegonnza.pase.costing;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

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

    @PostMapping
    public ResponseEntity<IngredientSummary> create(@Valid @RequestBody IngredientForm request) {
        IngredientSummary created = ingredients.create(request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public IngredientSummary update(@PathVariable long id, @Valid @RequestBody IngredientForm form) {
        return ingredients.update(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable long id) {
        ingredients.archive(id);
    }

    @PatchMapping("/{id}/price")
    public PriceChangeResult changePrice(@PathVariable long id, @Valid @RequestBody PriceChange change) {
        return ingredients.changePrice(id, change);
    }

    @GetMapping("/emojis")
    public List<EmojiFamilyView> emojis() {
        return EmojiFamilyView.all();
    }
}
