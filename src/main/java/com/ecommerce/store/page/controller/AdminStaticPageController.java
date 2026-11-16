package com.ecommerce.store.page.controller;

import com.ecommerce.store.page.dto.PageDto;
import com.ecommerce.store.page.dto.StaticPageRequest;
import com.ecommerce.store.page.service.StaticPageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin endpoints for static pages. */
@RestController
@RequestMapping("/api/admin/pages")
@RequiredArgsConstructor
public class AdminStaticPageController {
    private final StaticPageService service;

    // ----- static pages -----
    @GetMapping
    public List<PageDto> pages() {
        return service.adminPages();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PageDto createPage(@Valid @RequestBody StaticPageRequest r) {
        return service.createPage(r);
    }

    @PutMapping("/{id}")
    public PageDto updatePage(@PathVariable Long id, @Valid @RequestBody StaticPageRequest r) {
        return service.updatePage(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePage(@PathVariable Long id) {
        service.deletePage(id);
    }
}
