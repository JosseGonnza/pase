package io.github.jossegonnza.pase.costing;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/preparations")
public class PreparationController {

    private final PreparationService preparations;

    public PreparationController(PreparationService preparations) {
        this.preparations = preparations;
    }

    @PostMapping
    public ResponseEntity<PreparationView> create(@Valid @RequestBody PreparationForm form) {
        PreparationView created = preparations.create(form);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(created.id()))
                .body(created);
    }
}
