package com.ecommerce.store.review.controller;

import com.ecommerce.store.common.dto.PageResponse;
import com.ecommerce.store.review.dto.ReviewDto;
import com.ecommerce.store.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Admin endpoints for reviews. */
@RestController
@RequestMapping("/api/admin/reviews")
@RequiredArgsConstructor
public class AdminReviewController {
    private final ReviewService reviews;

    // ----- reviews -----
    @GetMapping
    public PageResponse<ReviewDto> reviews(@RequestParam(required = false) Boolean approved,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        return reviews.adminList(approved, page, size);
    }

    @PatchMapping("/{id}/approved")
    public ReviewDto approve(@PathVariable Long id, @RequestParam boolean value) {
        return reviews.setApproved(id, value);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable Long id) {
        reviews.delete(id);
    }

}
