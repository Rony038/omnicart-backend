package com.ecommerce.store.review.dto;

import java.time.Instant;

public record ReviewDto(Long id, Long productId, String productName, String reviewerName, int rating,
                        String comment, boolean approved, Instant createdAt) {}
