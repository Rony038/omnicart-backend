package com.ecommerce.store.category.dto;

import java.util.List;

public record CategoryDto(Long id, String name, String slug, String description, String imageUrl,
                          Long parentId, int sortOrder, boolean active, boolean featured,
                          String seoTitle, String seoDescription, String seoContent,
                          List<CategoryDto> children) {}