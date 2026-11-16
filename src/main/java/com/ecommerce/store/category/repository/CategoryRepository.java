package com.ecommerce.store.category.repository;

import java.util.List;
import java.util.Optional;

import com.ecommerce.store.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findBySlug(String slug);
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);
    boolean existsByParentId(Long parentId);
    List<Category> findByParentIsNullAndActiveTrueOrderBySortOrderAscNameAsc();
    List<Category> findByParentIsNullOrderBySortOrderAscNameAsc();
    List<Category> findByFeaturedTrueAndActiveTrueOrderBySortOrderAscNameAsc();
}
