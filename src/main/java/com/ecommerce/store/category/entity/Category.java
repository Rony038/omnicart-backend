package com.ecommerce.store.category.entity;

import com.ecommerce.store.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "categories")
@Getter
@Setter
public class Category extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 200)
    private String slug;

    @Column(length = 1000)
    private String description;

    private String imageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    @OneToMany(mappedBy = "parent")
    @OrderBy("sortOrder ASC, name ASC")
    private List<Category> children = new ArrayList<>();

    @Column(nullable = false)
    private int sortOrder;

    @Column(nullable = false)
    private boolean active = true;

    /** Shown in the "Popular Categories" section on the home page. */
    @Column(nullable = false)
    private boolean featured;

    private String seoTitle;

    @Column(length = 500)
    private String seoDescription;

    /** Long SEO text block displayed at the bottom of the category/home page. */
    @Column(columnDefinition = "TEXT")
    private String seoContent;
}
