package com.ecommerce.store.product.controller;

import com.ecommerce.store.category.service.CategoryService;
import com.ecommerce.store.common.dto.PageResponse;
import com.ecommerce.store.product.dto.ProductDetailDto;
import com.ecommerce.store.product.dto.ProductQuery;
import com.ecommerce.store.product.dto.ProductRequest;
import com.ecommerce.store.product.dto.ProductSummaryDto;
import com.ecommerce.store.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/** Admin CRUD for products. Requires ROLE_ADMIN. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminProductController {
    private final CategoryService categories;
    private final ProductService products;

    // ----- products -----
    @GetMapping("/products")
    public PageResponse<ProductSummaryDto> products(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var ids = categoryId == null ? null : categories.idsWithDescendants(categoryId);
        return products.search(new ProductQuery(q, ids, brandId, minPrice, maxPrice, active, inStock, sort, page, size));
    }

    @GetMapping("/products/{id}")
    public ProductDetailDto product(@PathVariable Long id) {
        return products.getById(id);
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDetailDto createProduct(@Valid @RequestBody ProductRequest r) {
        return products.create(r);
    }

    @PutMapping("/products/{id}")
    public ProductDetailDto updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest r) {
        return products.update(id, r);
    }

    @PatchMapping("/products/{id}/active")
    public ProductDetailDto setActive(@PathVariable Long id, @RequestParam boolean value) {
        return products.setActive(id, value);
    }

    @PatchMapping("/products/{id}/stock")
    public ProductDetailDto setStock(@PathVariable Long id, @RequestParam int quantity) {
        return products.setStock(id, quantity);
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        products.delete(id);
    }
}
