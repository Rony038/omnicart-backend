package com.ecommerce.store.page.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StaticPageRequest(@Size(max = 150) String slug, @NotBlank @Size(max = 255) String title,
                                    String content, Boolean published) {}
