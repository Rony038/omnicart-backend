package com.ecommerce.store.review.service;

import com.ecommerce.store.product.entity.Product;
import com.ecommerce.store.product.repository.ProductRepository;
import com.ecommerce.store.common.exception.BadRequestException;
import com.ecommerce.store.common.dto.PageResponse;
import com.ecommerce.store.common.exception.ResourceNotFoundException;
import com.ecommerce.store.review.dto.ReviewDto;
import com.ecommerce.store.review.dto.ReviewRequest;
import com.ecommerce.store.review.entity.Review;
import com.ecommerce.store.review.repository.ReviewRepository;
import com.ecommerce.store.user.service.CurrentUser;
import com.ecommerce.store.user.entity.User;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviews;
    private final ProductRepository products;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public PageResponse<ReviewDto> publicReviews(String productSlug, int page, int size) {
        Product p = products.findBySlug(productSlug).filter(Product::isActive)
                .orElseThrow(() -> ResourceNotFoundException.of("Product", productSlug));
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(reviews.findByProductIdAndApprovedTrue(p.getId(), pageable).map(this::toDto));
    }

    @Transactional
    public ReviewDto submit(Long productId, ReviewRequest r) {
        User user = currentUser.require();
        Product p = products.findById(productId)
                .orElseThrow(() -> ResourceNotFoundException.of("Product", productId));
        if (reviews.existsByProductIdAndUserId(productId, user.getId())) {
            throw new BadRequestException("You have already reviewed this product");
        }
        Review rv = new Review();
        rv.setProduct(p);
        rv.setUser(user);
        rv.setReviewerName(user.getFullName());
        rv.setRating(r.rating());
        rv.setComment(r.comment());
        rv.setApproved(false);
        return toDto(reviews.save(rv));
    }

    // ---------- admin ----------
    @Transactional(readOnly = true)
    public PageResponse<ReviewDto> adminList(Boolean approved, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = approved == null ? reviews.findAll(pageable) : reviews.findByApproved(approved, pageable);
        return PageResponse.from(result.map(this::toDto));
    }

    @Transactional
    public ReviewDto setApproved(Long id, boolean approved) {
        Review rv = find(id);
        rv.setApproved(approved);
        reviews.save(rv);
        recalculate(rv.getProduct());
        return toDto(rv);
    }

    @Transactional
    public void delete(Long id) {
        Review rv = find(id);
        Product p = rv.getProduct();
        reviews.delete(rv);
        reviews.flush();
        recalculate(p);
    }

    private Review find(Long id) {
        return reviews.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Review", id));
    }

    private void recalculate(Product p) {
        Double avg = reviews.averageRating(p.getId());
        p.setAverageRating(avg == null ? BigDecimal.ZERO : BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        p.setReviewCount((int) reviews.countByProductIdAndApprovedTrue(p.getId()));
        products.save(p);
    }

    private ReviewDto toDto(Review r) {
        return new ReviewDto(r.getId(), r.getProduct().getId(), r.getProduct().getName(), r.getReviewerName(),
                r.getRating(), r.getComment(), r.isApproved(), r.getCreatedAt());
    }
}
