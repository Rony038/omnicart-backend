package com.ecommerce.store.review.entity;

import com.ecommerce.store.product.entity.Product;
import com.ecommerce.store.common.entity.BaseEntity;
import com.ecommerce.store.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "reviews")
@Getter
@Setter
public class Review extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 150)
    private String reviewerName;

    @Column(nullable = false)
    private int rating;

    @Column(name = "comment_text", length = 2000)
    private String comment;

    /** Reviews appear publicly only after an admin approves them. */
    @Column(nullable = false)
    private boolean approved;
}
