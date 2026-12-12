package koda.helpdesk.category.dto;

import java.time.Instant;

import koda.helpdesk.category.model.Category;

public record CategoryResponse(
    Long id,
    String name,
    String description,
    Instant createdAt,
    Instant updatedAt) {
  public static CategoryResponse from(Category category) {
    return new CategoryResponse(
        category.getId(),
        category.getName(),
        category.getDescription(),
        category.getCreatedAt(),
        category.getUpdatedAt());
  }
}