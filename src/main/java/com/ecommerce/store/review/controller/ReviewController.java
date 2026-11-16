package com.ecommerce.store.review.controller;

import com.ecommerce.store.common.dto.PageResponse;
import com.ecommerce.store.review.dto.ReviewDto;
import com.ecommerce.store.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService service;

    @GetMapping("/products/{slug}/reviews")
    public PageResponse<ReviewDto> productReviews(@PathVariable String slug,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return service.publicReviews(slug, page, size);
    }
}
