package com.ecommerce.store.category.service;

import com.ecommerce.store.category.dto.CategoryDto;
import com.ecommerce.store.category.dto.CategoryRequest;
import com.ecommerce.store.product.repository.ProductRepository;
import com.ecommerce.store.category.repository.CategoryRepository;
import com.ecommerce.store.category.entity.Category;
import com.ecommerce.store.common.exception.BadRequestException;
import com.ecommerce.store.common.exception.ResourceNotFoundException;
import com.ecommerce.store.common.util.SlugUtil;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository repo;
    private final ProductRepository products;

    @Transactional(readOnly = true)
    public List<CategoryDto> publicTree() {
        return repo.findByParentIsNullAndActiveTrueOrderBySortOrderAscNameAsc()
                .stream().map(c -> toDto(c, true)).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> adminTree() {
        return repo.findByParentIsNullOrderBySortOrderAscNameAsc()
                .stream().map(c -> toDto(c, false)).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> featured() {
        return repo.findByFeaturedTrueAndActiveTrueOrderBySortOrderAscNameAsc()
                .stream().map(c -> toDto(c, true)).toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto getBySlug(String slug) {
        Category c = repo.findBySlug(slug).filter(Category::isActive)
                .orElseThrow(() -> ResourceNotFoundException.of("Category", slug));
        return toDto(c, true);
    }

    @Transactional(readOnly = true)
    public CategoryDto getById(Long id) {
        return toDto(find(id), false);
    }

    /** Ids of the category itself plus all its descendants (used for product filtering). */
    @Transactional(readOnly = true)
    public Set<Long> idsWithDescendants(Long categoryId) {
        Set<Long> ids = new HashSet<>();
        collect(find(categoryId), ids);
        return ids;
    }

    @Transactional(readOnly = true)
    public Set<Long> idsWithDescendantsBySlug(String slug) {
        Category c = repo.findBySlug(slug).filter(Category::isActive)
                .orElseThrow(() -> ResourceNotFoundException.of("Category", slug));
        Set<Long> ids = new HashSet<>();
        collect(c, ids);
        return ids;
    }

    @Transactional
    public CategoryDto create(CategoryRequest r) {
        Category c = new Category();
        apply(c, r);
        return toDto(repo.save(c), false);
    }

    @Transactional
    public CategoryDto update(Long id, CategoryRequest r) {
        Category c = find(id);
        apply(c, r);
        return toDto(repo.save(c), false);
    }

    @Transactional
    public void delete(Long id) {
        Category c = find(id);
        if (repo.existsByParentId(id)) throw new BadRequestException("Delete or move the subcategories first");
        if (products.existsByCategoryId(id)) throw new BadRequestException("This category still has products");
        repo.delete(c);
    }

    // ---------- helpers ----------
    private Category find(Long id) {
        return repo.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Category", id));
    }

    private void collect(Category c, Set<Long> ids) {
        ids.add(c.getId());
        c.getChildren().forEach(ch -> collect(ch, ids));
    }

    private void apply(Category c, CategoryRequest r) {
        boolean isNew = c.getId() == null;
        c.setName(r.name().trim());
        c.setDescription(r.description());
        c.setImageUrl(blankToNull(r.imageUrl()));
        c.setSortOrder(r.sortOrder() == null ? 0 : r.sortOrder());
        c.setActive(r.active() == null || r.active());
        c.setFeatured(r.featured() != null && r.featured());
        c.setSeoTitle(r.seoTitle());
        c.setSeoDescription(r.seoDescription());
        c.setSeoContent(r.seoContent());

        if (r.parentId() == null) {
            c.setParent(null);
        } else {
            Category parent = find(r.parentId());
            if (!isNew) {
                Set<Long> own = new HashSet<>();
                collect(c, own);
                if (own.contains(parent.getId())) {
                    throw new BadRequestException("A category cannot be moved under itself");
                }
            }
            c.setParent(parent);
        }

        Long selfId = c.getId();
        boolean hasSlug = r.slug() != null && !r.slug().isBlank();
        if (isNew || (hasSlug && !SlugUtil.slugify(r.slug()).equals(c.getSlug()))) {
            c.setSlug(SlugUtil.unique(hasSlug ? r.slug() : r.name(),
                    s -> selfId == null ? repo.existsBySlug(s) : repo.existsBySlugAndIdNot(s, selfId)));
        }
    }

    private CategoryDto toDto(Category c, boolean onlyActiveChildren) {
        List<CategoryDto> kids = c.getChildren().stream()
                .filter(ch -> !onlyActiveChildren || ch.isActive())
                .map(ch -> toDto(ch, onlyActiveChildren)).toList();
        return new CategoryDto(c.getId(), c.getName(), c.getSlug(), c.getDescription(), c.getImageUrl(),
                c.getParent() == null ? null : c.getParent().getId(), c.getSortOrder(), c.isActive(),
                c.isFeatured(), c.getSeoTitle(), c.getSeoDescription(), c.getSeoContent(), kids);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
