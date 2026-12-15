package com.scente.ecommerce.controller;

import com.scente.ecommerce.dto.ProductDTO;
import com.scente.ecommerce.dto.request.ProductRequest;
import com.scente.ecommerce.service.AuditLogService;
import com.scente.ecommerce.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService  productService;
    private final AuditLogService auditLogService;

    // GET /api/v1/products — PUBLIC, unchanged
    @GetMapping
    public ResponseEntity<Page<ProductDTO>> getProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0")    int page,
            @RequestParam(defaultValue = "12")   int size,
            @RequestParam(defaultValue = "name") String sortBy) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));

        if (name != null || categoryId != null
                || minPrice != null || maxPrice != null) {
            return ResponseEntity.ok(productService
                .searchProducts(name, categoryId, minPrice, maxPrice, pageable));
        }
        return ResponseEntity.ok(productService.getAllProducts(pageable));
    }

    // GET /api/v1/products/{id} — PUBLIC, unchanged
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    // POST /api/v1/products/create — multipart/form-data
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> createProduct(
            @RequestParam("name")                                         String name,
            @RequestParam(value = "description",   required = false)      String description,
            @RequestParam("price")                                        BigDecimal price,
            @RequestParam(value = "sku",           required = false)      String sku,
            @RequestParam("categoryId")                                   Long categoryId,
            @RequestParam(value = "weightKg",      defaultValue = "0")    BigDecimal weightKg,
            @RequestParam("initialStock")                                 Integer initialStock,
            @RequestParam(value = "lowStockAlert", defaultValue = "10")   Integer lowStockAlert,
            @RequestParam(value = "isActive",      defaultValue = "true") boolean isActive,
            @RequestPart(value = "image",          required = false)      MultipartFile image,
            @AuthenticationPrincipal UserDetails admin) {

        // Build request object
        ProductRequest request = new ProductRequest();
        request.setName(name);
        request.setDescription(description);
        request.setPrice(price);
        request.setSku(sku);
        request.setCategoryId(categoryId);
        request.setWeightKg(weightKg);
        request.setInitialStock(initialStock);
        request.setLowStockAlert(lowStockAlert);
        request.setImage(image);

        ProductDTO created = productService.createProduct(request);

        auditLogService.log(
            admin,
            "PRODUCT_CREATED",
            "Product",
            created.getId(),
            "Admin created product: " + created.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/v1/products/{id} — unchanged, still JSON
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request,
            @AuthenticationPrincipal UserDetails admin) {

        ProductDTO updated = productService.updateProduct(id, request);

        auditLogService.log(
            admin,
            "PRODUCT_UPDATED",
            "Product",
            id,
            "Admin updated product: " + updated.getName()
        );

        return ResponseEntity.ok(updated);
    }

    // DELETE /api/v1/products/{id} — unchanged
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails admin) {

        ProductDTO product = productService.getById(id);
        productService.deleteProduct(id);

        auditLogService.log(
            admin,
            "PRODUCT_DELETED",
            "Product",
            id,
            "Admin deleted product: " + product.getName()
        );

        return ResponseEntity.noContent().build();
    }

    // PATCH /api/v1/products/{id}/status — toggle active/inactive
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> toggleProductStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails admin) {

        ProductDTO updated = productService.toggleProductStatus(id);

        auditLogService.log(
            admin,
            "PRODUCT_STATUS_TOGGLED",
            "Product",
            id,
            "Admin set product \"" + updated.getName() + "\" to "
                + (updated.isActive() ? "ACTIVE" : "INACTIVE")
        );

        return ResponseEntity.ok(updated);
    }
}