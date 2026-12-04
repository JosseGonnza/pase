package io.github.jossegonnza.pase.costing;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DishRepository extends JpaRepository<Dish, Long> {

    List<Dish> findByPublishedTrueOrderByIdAsc();

    List<Dish> findByCategory(Category category);

    List<Dish> findByArchivedFalse(Sort sort);
}
