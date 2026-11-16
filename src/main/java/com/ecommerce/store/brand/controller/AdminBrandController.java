package com.ecommerce.store.brand.controller;

import com.ecommerce.store.brand.dto.BrandDto;
import com.ecommerce.store.brand.dto.BrandRequest;
import com.ecommerce.store.brand.service.BrandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin CRUD for brands. Requires ROLE_ADMIN. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminBrandController {
    private final BrandService brands;

    // ----- brands -----
    @GetMapping("/brands")
    public List<BrandDto> brands() {
        return brands.adminList();
    }

    @PostMapping("/brands")
    @ResponseStatus(HttpStatus.CREATED)
    public BrandDto createBrand(@Valid @RequestBody BrandRequest r) {
        return brands.create(r);
    }

    @PutMapping("/brands/{id}")
    public BrandDto updateBrand(@PathVariable Long id, @Valid @RequestBody BrandRequest r) {
        return brands.update(id, r);
    }

    @DeleteMapping("/brands/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBrand(@PathVariable Long id) {
        brands.delete(id);
    }

}
