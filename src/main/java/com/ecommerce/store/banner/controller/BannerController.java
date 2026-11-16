package com.ecommerce.store.banner.controller;

import com.ecommerce.store.banner.dto.BannerDto;
import com.ecommerce.store.banner.dto.BannerRequest;
import com.ecommerce.store.banner.enums.BannerPosition;
import com.ecommerce.store.banner.service.BannerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class BannerController {
    private final BannerService service;

    @GetMapping("/banners")
    public List<BannerDto> banners(@RequestParam(defaultValue = "HERO") BannerPosition position) {
        return service.publicBanners(position);
    }

}
