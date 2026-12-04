package io.github.jossegonnza.pase.costing;

import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/components")
public class ComponentController {

    private final ComponentRepository components;

    public ComponentController(ComponentRepository components) {
        this.components = components;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ComponentOption> list() {
        return components.findByArchivedFalse(Sort.by("name")).stream().map(ComponentOption::from).toList();
    }
}
