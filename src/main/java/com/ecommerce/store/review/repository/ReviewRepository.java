package com.ecommerce.store.review.repository;

import com.ecommerce.store.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByProductIdAndApprovedTrue(Long productId, Pageable pageable);

    Page<Review> findByApproved(boolean approved, Pageable pageable);

    boolean existsByProductIdAndUserId(Long productId, Long userId);

    long countByProductIdAndApprovedTrue(Long productId);

    long countByApprovedFalse();

    void deleteByProductId(Long productId);

    @Query("select avg(r.rating) from Review r where r.product.id = :productId and r.approved = true")
    Double averageRating(@Param("productId") Long productId);
}
