package koda.helpdesk.category.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import koda.helpdesk.category.model.Category;

@Repository
public class InMemoryCategoryRepository implements CategoryRepository {

  private final Map<Long, Category> store = new ConcurrentHashMap<>();
  private final AtomicLong sequence = new AtomicLong(0);

  @Override
  public Category save(Category category) {
    if (category.getId() == null) {
      category.setId(sequence.incrementAndGet());
    }
    store.put(category.getId(), category);
    return category;
  }

  @Override
  public List<Category> findAll() {
    return store.values().stream()
        .sorted(Comparator.comparing(Category::getId))
        .toList();
  }

  @Override
  public Optional<Category> findById(Long id) {
    return Optional.ofNullable(store.get(id));
  }

  @Override
  public boolean existsById(Long id) {
    return id != null && store.containsKey(id);
  }

  @Override
  public boolean existsByNameIgnoreCase(String name) {
    if (name == null) {
      return false;
    }
    return store.values().stream()
        .anyMatch(c -> c.getName().equalsIgnoreCase(name.trim()));
  }

  @Override
  public boolean existsByNameIgnoreCaseAndIdNot(String name, Long id) {
    if (name == null) {
      return false;
    }
    return store.values().stream()
        .anyMatch(c -> !c.getId().equals(id) && c.getName().equalsIgnoreCase(name.trim()));
  }

  @Override
  public void deleteById(Long id) {
    store.remove(id);
  }
}
