package com.ecommerce.store.banner.controller;

import com.ecommerce.store.banner.dto.BannerDto;
import com.ecommerce.store.banner.dto.BannerRequest;
import com.ecommerce.store.banner.service.BannerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/banners")
@RequiredArgsConstructor
public class AdminBannerController {
    private final BannerService service;
    // ----- banners -----
    @GetMapping
    public List<BannerDto> banners() {
        return service.adminBanners();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BannerDto createBanner(@Valid @RequestBody BannerRequest r) {
        return service.createBanner(r);
    }

    @PutMapping("/{id}")
    public BannerDto updateBanner(@PathVariable Long id, @Valid @RequestBody BannerRequest r) {
        return service.updateBanner(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBanner(@PathVariable Long id) {
        service.deleteBanner(id);
    }

}
