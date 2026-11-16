package com.ecommerce.store.page.controller;

import com.ecommerce.store.page.dto.PageDto;
import com.ecommerce.store.page.service.StaticPageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class StaticPageController {
    private final StaticPageService service;

    @GetMapping("/pages/{slug}")
    public PageDto page(@PathVariable String slug) {
        return service.publicPage(slug);
    }
}
