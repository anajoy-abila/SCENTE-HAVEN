package com.scente.ecommerce.service;

import com.scente.ecommerce.dto.CategoryDTO;
import com.scente.ecommerce.dto.request.CategoryRequest;
import com.scente.ecommerce.model.Category;
import com.scente.ecommerce.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // GET all categories
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll()
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // POST create category
    public CategoryDTO createCategory(CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new RuntimeException(
                "Category already exists: " + request.getName());
        }

        Category category = Category.builder()
            .name(request.getName())
            .description(request.getDescription())
            .slug(generateSlug(request.getName()))
            .build();

        return toDTO(categoryRepository.save(category));
    }

    // Convert entity to DTO
    private CategoryDTO toDTO(Category entity) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setSlug(entity.getSlug());
        return dto;
    }

    // Generate URL-friendly slug from name
    // e.g. "Home & Garden" → "home-garden"
    private String generateSlug(String name) {
        return name.toLowerCase()
            .replaceAll("[^a-z0-9\\s]", "")
            .trim()
            .replaceAll("\\s+", "-");
    }
}
