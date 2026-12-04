package io.github.jossegonnza.pase.costing;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PreparationRepository extends JpaRepository<Preparation, Long> {

    List<Preparation> findByArchivedFalse(Sort sort);
}
