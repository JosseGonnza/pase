package io.github.jossegonnza.pase.costing;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/dishes")
public class DishController {

    private final DishService dishes;

    public DishController(DishService dishes) {
        this.dishes = dishes;
    }

    @PostMapping
    public ResponseEntity<DishView> create(@Valid @RequestBody DishForm form) {
        DishView created = dishes.create(form);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(created.id()))
                .body(created);
    }
}
