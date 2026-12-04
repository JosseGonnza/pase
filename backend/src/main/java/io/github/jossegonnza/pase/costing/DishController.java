package io.github.jossegonnza.pase.costing;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/dishes")
public class DishController {

    private final DishService dishes;

    public DishController(DishService dishes) {
        this.dishes = dishes;
    }

    @GetMapping
    public List<DishSummary> list() {
        return dishes.list();
    }

    @GetMapping("/{id}")
    public DishView show(@PathVariable long id) {
        return dishes.show(id);
    }

    @PutMapping("/{id}")
    public DishView update(@PathVariable long id, @Valid @RequestBody DishForm form) {
        return dishes.update(id, form);
    }

    @PutMapping("/{id}/published")
    public DishView publish(@PathVariable long id, @Valid @RequestBody Publication publication) {
        return dishes.publish(id, publication);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable long id) {
        dishes.archive(id);
    }

    @PostMapping
    public ResponseEntity<DishView> create(@Valid @RequestBody DishForm form) {
        DishView created = dishes.create(form);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(created.id()))
                .body(created);
    }
}
