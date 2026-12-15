package com.scente.ecommerce.service;

import com.scente.ecommerce.dto.ProductDTO;
import com.scente.ecommerce.dto.request.ProductRequest;
import com.scente.ecommerce.model.*;
import com.scente.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository   productRepository;
    private final CategoryRepository  categoryRepository;
    private final InventoryRepository inventoryRepository;
    private final FileStorageService  fileStorageService;  // ← added

    // GET all products (paginated)
    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        return productRepository.findByIsActiveTrue(pageable)
            .map(this::toDTO);
    }

    // GET with search filters
    public Page<ProductDTO> searchProducts(String name, Long categoryId,
            BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository
            .searchProducts(name, categoryId, minPrice, maxPrice, pageable)
            .map(this::toDTO);
    }

    // GET single product
    public ProductDTO getById(Long id) {
        return toDTO(findProductOrThrow(id));
    }

    // GET single product by SKU
    public ProductDTO getBySku(String sku) {
        Product product = productRepository.findBySku(sku)
            .orElseThrow(() -> new RuntimeException("Product not found: " + sku));
        return toDTO(product);
    }

    // POST create product
    @Transactional
    public ProductDTO createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new RuntimeException(
                "Category not found: " + request.getCategoryId()));

        // Uploaded file takes priority over a typed URL
        String imageUrl;
        if (request.getImage() != null && !request.getImage().isEmpty()) {
            imageUrl = fileStorageService.store(request.getImage());
        } else {
            imageUrl = request.getImageUrl();   // null is fine
        }

        Product product = Product.builder()
            .name(request.getName())
            .description(request.getDescription())
            .price(request.getPrice())
            .sku(request.getSku())
            .imageUrl(imageUrl)
            .weightKg(request.getWeightKg() != null
                ? request.getWeightKg() : BigDecimal.ZERO)
            .category(category)
            .isActive(true)
            .build();

        product = productRepository.save(product);

        // Create inventory record
        int lowAlert = (request.getLowStockAlert() != null)
            ? request.getLowStockAlert() : 10;

        Inventory inventory = Inventory.builder()
            .product(product)
            .quantity(request.getInitialStock())
            .lowStockAlert(lowAlert)            // ← now saved correctly
            .build();
        inventoryRepository.save(inventory);

        return toDTO(product);
    }

    // PUT update product — unchanged, still JSON
    @Transactional
    public ProductDTO updateProduct(Long id, ProductRequest request) {
        Product product = findProductOrThrow(id);
        Category category = categoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new RuntimeException("Category not found"));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setSku(request.getSku());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(category);
        if (request.getWeightKg() != null) {
            product.setWeightKg(request.getWeightKg());
        }

        return toDTO(productRepository.save(product));
    }

    // DELETE — soft delete + clean up image file
    @Transactional
    public void deleteProduct(Long id) {
        Product product = findProductOrThrow(id);
        fileStorageService.delete(product.getImageUrl()); // ← delete image
        product.setActive(false);
        productRepository.save(product);
    }
    

    @Transactional
    public ProductDTO toggleProductStatus(Long id) {
        Product product = findProductOrThrow(id);
        product.setActive(!product.isActive());
        return toDTO(productRepository.save(product));
}

    // Helper
    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    // DTO mapper — unchanged
    private ProductDTO toDTO(Product p) {
        ProductDTO dto = new ProductDTO();
        dto.setId(p.getId());
        dto.setName(p.getName());
        dto.setDescription(p.getDescription());
        dto.setPrice(p.getPrice());
        dto.setSku(p.getSku());
        dto.setImageUrl(p.getImageUrl());
        dto.setWeightKg(p.getWeightKg());
        dto.setActive(p.isActive());

        if (p.getCategory() != null) {
            dto.setCategoryId(p.getCategory().getId());
            dto.setCategoryName(p.getCategory().getName());
            dto.setSafetyInstructions(p.getCategory().getSafetyInstructions());
        }
        if (p.getInventory() != null) {
            int qty = p.getInventory().getQuantity();
            dto.setStockQuantity(qty);
            dto.setInStock(qty > 0);
        }
        return dto;
    }

    private static final List<String> CATEGORY_ORDER = List.of(
        "Scented Candles",
        "Linen Spray",
        "Reed Diffuser",
        "Car Fresheners",
        "Product Refills",
        "Other Items"
    );

public Map<String, List<ProductDTO>> getGroupedProducts() {
    Pageable pageable = PageRequest.of(0, 200, Sort.by("id").ascending()); // ← sort by id

    List<ProductDTO> all = productRepository.findByIsActiveTrue(pageable)
        .map(this::toDTO)
        .getContent();

    Map<String, List<ProductDTO>> grouped = all.stream()
        .collect(Collectors.groupingBy(
            p -> p.getCategoryName() != null
                ? p.getCategoryName() : "Other Items"
        ));

    Map<String, List<ProductDTO>> ordered = new LinkedHashMap<>();
    for (String cat : CATEGORY_ORDER) {
        if (grouped.containsKey(cat)) {
            List<ProductDTO> sorted = grouped.get(cat).stream()
                .sorted(Comparator.comparingLong(ProductDTO::getId)) // ← sort by id
                .collect(Collectors.toList());
            ordered.put(cat, sorted);
        }
    }
    return ordered;
}
}