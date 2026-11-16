package com.ecommerce.store.brand.repository;

import java.util.List;

import com.ecommerce.store.brand.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);
    List<Brand> findByActiveTrueOrderByNameAsc();
    List<Brand> findAllByOrderByNameAsc();
}
