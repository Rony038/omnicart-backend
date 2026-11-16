package com.ecommerce.store.category.controller;

import com.ecommerce.store.category.dto.CategoryDto;
import com.ecommerce.store.category.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
/** Everything the storefront needs to browse the catalog. No authentication required. */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService service;

    @GetMapping("/categories")
    public List<CategoryDto> categoryTree() {
        return service.publicTree();
    }

    @GetMapping("/categories/featured")
    public List<CategoryDto> featuredCategories() {
        return service.featured();
    }

    @GetMapping("/categories/{slug}")
    public CategoryDto category(@PathVariable String slug) {
        return service.getBySlug(slug);
    }

}
