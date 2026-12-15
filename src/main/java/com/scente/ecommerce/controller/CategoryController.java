package com.scente.ecommerce.controller;

import com.scente.ecommerce.dto.CategoryDTO;
import com.scente.ecommerce.dto.request.CategoryRequest;
import com.scente.ecommerce.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    // GET /api/v1/categories — PUBLIC
    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    // POST /api/v1/categories — ADMIN ONLY
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryDTO> createCategory(
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(categoryService.createCategory(request));
    }
}
