package com.ecommerce.store.product.controller;

import com.ecommerce.store.category.service.CategoryService;
import com.ecommerce.store.common.dto.PageResponse;
import com.ecommerce.store.product.dto.ProductDetailDto;
import com.ecommerce.store.product.dto.ProductQuery;
import com.ecommerce.store.product.dto.ProductSummaryDto;
import com.ecommerce.store.product.service.ProductService;
import com.ecommerce.store.review.dto.ReviewDto;
import com.ecommerce.store.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/** Everything the storefront needs to browse the catalog. No authentication required. */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    private final ReviewService reviewService;
    private final CategoryService categoryService;

    /** sort: newest (default) | price_asc | price_desc | popular | name */
    @GetMapping("/products")
    public PageResponse<ProductSummaryDto> products(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var ids = category == null || category.isBlank() ? null : categoryService.idsWithDescendantsBySlug(category);
        return productService.search(new ProductQuery(q, ids, brandId, minPrice, maxPrice, true, inStock, sort, page, size));
    }

    @GetMapping("/products/best-offers")
    public List<ProductSummaryDto> bestOffers(@RequestParam(defaultValue = "20") int limit) {
        return productService.bestOffers(limit);
    }

    @GetMapping("/products/featured")
    public List<ProductSummaryDto> featured(@RequestParam(defaultValue = "20") int limit) {
        return productService.featured(limit);
    }

    @GetMapping("/products/top-selling")
    public List<ProductSummaryDto> topSelling(@RequestParam(defaultValue = "20") int limit) {
        return productService.topSelling(limit);
    }

    @GetMapping("/products/new-arrivals")
    public List<ProductSummaryDto> newArrivals(@RequestParam(defaultValue = "20") int limit) {
        return productService.newArrivals(limit);
    }

    @GetMapping("/products/{slug}")
    public ProductDetailDto product(@PathVariable String slug) {
        return productService.getBySlug(slug);
    }

    @GetMapping("/products/{slug}/related")
    public List<ProductSummaryDto> related(@PathVariable String slug, @RequestParam(defaultValue = "8") int limit) {
        return productService.related(slug, limit);
    }
}
