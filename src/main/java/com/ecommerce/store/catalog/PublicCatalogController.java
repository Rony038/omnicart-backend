package com.ecommerce.store.catalog;

import com.ecommerce.store.brand.service.BrandService;
import com.ecommerce.store.category.service.CategoryService;

import com.ecommerce.store.product.service.ProductService;
import com.ecommerce.store.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Everything the storefront needs to browse the catalog. No authentication required. */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicCatalogController {

    private final CategoryService categories;
    private final BrandService brands;
    private final ProductService products;
    private final ReviewService reviews;





}
