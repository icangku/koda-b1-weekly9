package koda.helpdesk.category.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import koda.helpdesk.category.dto.CategoryResponse;
import koda.helpdesk.category.dto.SaveCategoryRequest;
import koda.helpdesk.category.model.Category;
import koda.helpdesk.category.repository.CategoryRepository;
import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

  private final CategoryRepository categoryRepository;

  @Override
  public CategoryResponse create(SaveCategoryRequest request) {
    String normalizedName = request.name().trim();
    if (categoryRepository.existsByNameIgnoreCase(normalizedName)) {
      throw new BusinessRuleException("DUPLICATE_CATEGORY", "Category name already exists: " + normalizedName);
    }

    Instant now = Instant.now();
    Category category = Category.builder()
        .name(normalizedName)
        .description(request.description() != null ? request.description().trim() : null)
        .createdAt(now)
        .updatedAt(now)
        .build();

    Category saved = categoryRepository.save(category);
    log.info("Created category id={} name={}", saved.getId(), saved.getName());
    return CategoryResponse.from(saved);
  }

  @Override
  public List<CategoryResponse> getAll() {
    return categoryRepository.findAll().stream()
        .map(CategoryResponse::from)
        .toList();
  }

  @Override
  public CategoryResponse getById(Long id) {
    Category category = categoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    return CategoryResponse.from(category);
  }

  @Override
  public CategoryResponse update(Long id, SaveCategoryRequest request) {
    Category existing = categoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

    String normalizedName = request.name().trim();
    if (categoryRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
      throw new BusinessRuleException("DUPLICATE_CATEGORY", "Category name already exists: " + normalizedName);
    }

    existing.setName(normalizedName);
    existing.setDescription(request.description() != null ? request.description().trim() : null);
    existing.setUpdatedAt(Instant.now());

    Category updated = categoryRepository.save(existing);
    log.info("Updated category id={} name={}", updated.getId(), updated.getName());
    return CategoryResponse.from(updated);
  }

  @Override
  public void delete(Long id) {
    if (!categoryRepository.existsById(id)) {
      throw new ResourceNotFoundException("Category not found with id: " + id);
    }
    categoryRepository.deleteById(id);
    log.info("Deleted category id={}", id);
  }
}
