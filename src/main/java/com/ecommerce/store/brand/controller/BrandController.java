package com.ecommerce.store.brand.controller;

import com.ecommerce.store.brand.dto.BrandDto;
import com.ecommerce.store.brand.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
/** Everything the storefront needs to browse the catalog. No authentication required. */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class BrandController {
    private final BrandService service;

    @GetMapping("/brands")
    public List<BrandDto> brands() {
        return service.publicList();
    }


}
