package koda.helpdesk.category.repository;

import java.util.List;
import java.util.Optional;

import koda.helpdesk.category.model.Category;

public interface CategoryRepository {
  Category save(Category category);

  List<Category> findAll();

  Optional<Category> findById(Long id);

  boolean existsById(Long id);

  boolean existsByNameIgnoreCase(String name);

  boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

  void deleteById(Long id);
}
