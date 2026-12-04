package io.github.jossegonnza.pase.costing;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PreparationService {

    private final PreparationRepository preparations;
    private final ComponentRepository components;

    public PreparationService(PreparationRepository preparations, ComponentRepository components) {
        this.preparations = preparations;
        this.components = components;
    }

    @Transactional(readOnly = true)
    public List<PreparationSummary> list() {
        return preparations.findByArchivedFalse(Sort.by("name")).stream().map(PreparationSummary::from).toList();
    }

    @Transactional(readOnly = true)
    public PreparationView show(long id) {
        return PreparationView.from(find(id));
    }

    @Transactional
    public PreparationView create(PreparationForm form) {
        String name = form.name().strip();
        if (components.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException(name);
        }
        Preparation preparation = new Preparation(name, form.baseUnit(), form.yieldQuantity());
        preparation.describeMethod(form.method());
        preparation.replaceLines(recipe(form.lines()));
        return PreparationView.from(preparations.save(preparation));
    }

    @Transactional
    public PreparationView update(long id, PreparationForm form) {
        Preparation preparation = find(id);
        String name = form.name().strip();
        if (components.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateNameException(name);
        }
        if (form.baseUnit() != preparation.getBaseUnit()) {
            throw new IllegalArgumentException("The base unit of a preparation cannot change");
        }
        preparation.rename(name);
        preparation.changeYield(form.yieldQuantity());
        preparation.describeMethod(form.method());
        preparation.replaceLines(recipe(form.lines()));
        return PreparationView.from(preparation);
    }

    @Transactional
    public void archive(long id) {
        find(id).archive();
    }

    private Preparation find(long id) {
        return preparations.findById(id).orElseThrow(() -> new ComponentNotFoundException(id));
    }

    private List<RecipeLine> recipe(List<LineForm> lines) {
        return lines.stream()
                .map(line -> new RecipeLine(component(line.componentId()), line.quantity()))
                .toList();
    }

    private Component component(long id) {
        return components.findById(id).orElseThrow(() ->
                new IllegalArgumentException("There is no ingredient or preparation with id " + id));
    }
}
