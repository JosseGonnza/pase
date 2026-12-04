package io.github.jossegonnza.pase.costing;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ComponentRepository extends JpaRepository<Component, Long> {

    boolean existsByNameIgnoreCase(String name);
}
