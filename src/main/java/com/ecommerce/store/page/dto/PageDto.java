package com.ecommerce.store.page.dto;

import com.ecommerce.store.page.entity.StaticPage;

public record PageDto(Long id, String slug, String title, String content, boolean published) {
    public static PageDto from(StaticPage p) {
        return new PageDto(p.getId(), p.getSlug(), p.getTitle(), p.getContent(), p.isPublished());
    }
}