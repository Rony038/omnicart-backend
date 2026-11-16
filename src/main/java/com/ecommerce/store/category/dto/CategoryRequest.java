package com.ecommerce.store.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 200) String slug,
        @Size(max = 1000) String description,
        String imageUrl,
        Long parentId,
        Integer sortOrder,
        Boolean active,
        Boolean featured,
        String seoTitle,
        @Size(max = 500) String seoDescription,
        String seoContent) {}