// src/main/java/com/scente/ecommerce/controller/PageController.java

package com.scente.ecommerce.controller;

import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.scente.ecommerce.dto.ProductDTO;
import com.scente.ecommerce.service.ProductService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.ui.Model;


import java.util.List;
import java.util.Map;


@Controller  // ← NOT @RestController — this renders HTML pages
public class PageController {


    private final ProductService productService;

    public PageController(ProductService productService) {
    this.productService = productService;
    }

    // GET /login → shows log_in.html
    @GetMapping("/login")
    public String loginPage() {
        return "log_in";   // maps to templates/log_in.html
    }

        @GetMapping("/home/login")
    public String HomeloginPage() {
        return "log_in";   // maps to templates/log_in.html
    }


    // GET /sign-up → shows sign_up.html
    @GetMapping("/sign-up")
    public String signUpPage() {
        return "sign_up";  // maps to templates/sign_up.html
    }

    // GET /reset-password?token=abc123
    @GetMapping("/reset-password")
    public String resetPasswordPage() {
        return "reset-password"; // resolves to templates/reset-password.html
    }
    // GET /home → shows page1.html (your landing page)
    @GetMapping("/home")
    public String homePage() {
        return "page1";    // maps to templates/page1.html
    }

    // GET / → also goes to landing page
    @GetMapping("/")
    public String rootPage() {
        return "page1";
    }


    @GetMapping("/home/all-products")
    public String allProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Long category,
            Model model) {

        String effectiveSort = (sort != null) ? sort : "default";
        boolean isDefault = effectiveSort.equals("default") && category == null && (search == null || search.isBlank());

        if (isDefault) {
            // Use ordered grouped map
            Map<String, List<ProductDTO>> grouped = productService.getGroupedProducts();
            model.addAttribute("grouped", grouped);
            model.addAttribute("products", List.of());
        } else {
            // Build Sort from URL param
            Sort sortOrder = switch (effectiveSort) {
                case "price-asc"  -> Sort.by("price").ascending();
                case "price-desc" -> Sort.by("price").descending();
                case "name-asc"   -> Sort.by("name").ascending();
                case "name-desc"  -> Sort.by("name").descending();
                default           -> Sort.by("name").ascending();
            };

            Pageable pageable = PageRequest.of(0, 200, sortOrder);
            List<ProductDTO> products = productService
                .searchProducts(search, category, null, null, pageable)
                .getContent();

            // Still group but unordered (for flat view, this is unused)
            Map<String, List<ProductDTO>> grouped = products.stream()
                .collect(Collectors.groupingBy(
                    p -> p.getCategoryName() != null ? p.getCategoryName() : "Other Items"
                ));

            model.addAttribute("products", products);
            model.addAttribute("grouped", grouped);
        }

        model.addAttribute("currentSort", effectiveSort);
        model.addAttribute("currentSearch", search != null ? search : "");
        model.addAttribute("currentCategory", category);

        return "all_products";
    }


    @GetMapping("/home/all-products/{sku}")
    public String productDetail(@PathVariable String sku, Model model) {
        ProductDTO product = productService.getBySku(sku);
        model.addAttribute("product", product);
        return "product_detail"; // → templates/product_detail.html
    }

    @GetMapping("/home/promo-bundles/{sku}")
    public String bundleDetail(@PathVariable String sku, Model model) {
        ProductDTO bundle = productService.getBySku(sku);
        model.addAttribute("product", bundle); // ← was "bundle", must be "product"
        return "product_detail";
    }  

    @GetMapping("/home/promo-bundles")
    public String promoBundle(Model model) {
        Pageable pageable = PageRequest.of(0, 50, Sort.by("name"));

        model.addAttribute("promoBundles",
            productService.searchProducts(null, 7L, null, null, pageable).getContent());
        model.addAttribute("bestSellerBundles",
            productService.searchProducts(null, 8L, null, null, pageable).getContent());
        model.addAttribute("refillSaverBundles",
            productService.searchProducts(null, 9L, null, null, pageable).getContent());

        return "promo_bundles";
    }
    
    @GetMapping("/home/cart")
    public String cart() {
        return "cart";
    }

    @GetMapping("/home/shipping-info")
    public String shippingInfo() {
        return "shipping_info";
    }

    @GetMapping("/home/checkout")
    public String checkout() {
        return "checkout";
    }

    @GetMapping("/home/success-order")
    public String successOrder() {
        return "success";
    }

    @GetMapping("/home/profile")
    public String profile() {
        return "profile";
    }    

    @GetMapping("/home/purchase")
    public String purchase() {
        return "purchase";
    } 

    @GetMapping("/home/shipping-policy")
    public String deliveriryInformation() {
        return "shipping_policy";
    }

        @GetMapping("/home/returns-and-refunds")
    public String returnsAndRefunds() {
        return "returns_and_refunds";
    }

        @GetMapping("/home/terms-and-policies")
    public String termsAndPolicies() {
        return "terms_and_policies";
    }

    @GetMapping("/home/privacy-policy")
    public String privacyPolicy() {
        return "privacy_policy";
    }

    

    // GET /admin/dashboard → shows admin dashboard
    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin_dashboard"; // maps to templates/admin/dashboard.html
    }

    @GetMapping("/admin/login")
    public String adminLogout() {
        return "log_in"; // maps to templates/admin/dashboard.html
    }
}