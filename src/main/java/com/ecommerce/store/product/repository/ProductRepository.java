package com.ecommerce.store.product.repository;

import com.ecommerce.store.product.entity.Product;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @Override
    @EntityGraph(attributePaths = {"category", "brand"})
    Page<Product> findAll(Specification<Product> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "category.parent", "brand"})
    Optional<Product> findBySlug(String slug);

    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);
    boolean existsBySku(String sku);
    boolean existsBySkuAndIdNot(String sku, Long id);
    boolean existsByCategoryId(Long categoryId);
    boolean existsByBrandId(Long brandId);

    @EntityGraph(attributePaths = {"category", "brand"})
    List<Product> findByActiveTrueAndSalePriceIsNotNullOrderByUpdatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"category", "brand"})
    List<Product> findByActiveTrueAndFeaturedTrueOrderByUpdatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"category", "brand"})
    List<Product> findByActiveTrueOrderBySoldCountDescCreatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"category", "brand"})
    List<Product> findByActiveTrueOrderByCreatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"category", "brand"})
    List<Product> findByActiveTrueAndCategoryIdAndIdNotOrderByCreatedAtDesc(Long categoryId, Long id, Pageable pageable);

    long countByActiveTrueAndStockQuantityLessThanEqual(int quantity);

    /** Row-locks the products while an order is being placed so stock cannot be oversold. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id in :ids order by p.id")
    List<Product> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);
}
