package com.ecommerce.store.category.controller;

import com.ecommerce.store.category.dto.CategoryDto;
import com.ecommerce.store.category.dto.CategoryRequest;
import com.ecommerce.store.category.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin CRUD for categories. Requires ROLE_ADMIN. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminCategoryController {
    private final CategoryService service;

    // ----- categories -----
    @GetMapping("/categories")
    public List<CategoryDto> categoryTree() {
        return service.adminTree();
    }

    @GetMapping("/categories/{id}")
    public CategoryDto category(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDto createCategory(@Valid @RequestBody CategoryRequest r) {
        return service.create(r);
    }

    @PutMapping("/categories/{id}")
    public CategoryDto updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest r) {
        return service.update(id, r);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        service.delete(id);
    }
}
