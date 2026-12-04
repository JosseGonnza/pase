package io.github.jossegonnza.pase.costing;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/preparations")
public class PreparationController {

    private final PreparationService preparations;

    public PreparationController(PreparationService preparations) {
        this.preparations = preparations;
    }

    @GetMapping
    public List<PreparationSummary> list() {
        return preparations.list();
    }

    @GetMapping("/{id}")
    public PreparationView show(@PathVariable long id) {
        return preparations.show(id);
    }

    @PutMapping("/{id}")
    public PreparationView update(@PathVariable long id, @Valid @RequestBody PreparationForm form) {
        return preparations.update(id, form);
    }

    @PostMapping
    public ResponseEntity<PreparationView> create(@Valid @RequestBody PreparationForm form) {
        PreparationView created = preparations.create(form);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(created.id()))
                .body(created);
    }
}
