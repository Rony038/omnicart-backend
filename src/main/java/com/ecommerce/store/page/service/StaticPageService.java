package com.ecommerce.store.page.service;

import com.ecommerce.store.banner.repository.BannerRepository;
import com.ecommerce.store.common.exception.ResourceNotFoundException;
import com.ecommerce.store.common.util.SlugUtil;
import com.ecommerce.store.page.dto.PageDto;
import com.ecommerce.store.page.dto.StaticPageRequest;
import com.ecommerce.store.page.entity.StaticPage;
import com.ecommerce.store.page.repository.StaticPageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StaticPageService {
    private final StaticPageRepository pages;

    // ---------- static pages ----------
    @Transactional(readOnly = true)
    public PageDto publicPage(String slug) {
        return pages.findBySlugAndPublishedTrue(slug).map(PageDto::from)
                .orElseThrow(() -> ResourceNotFoundException.of("Page", slug));
    }

    @Transactional(readOnly = true)
    public List<PageDto> adminPages() {
        return pages.findAllByOrderByTitleAsc().stream().map(PageDto::from).toList();
    }

    @Transactional
    public PageDto createPage(StaticPageRequest r) {
        StaticPage p = new StaticPage();
        applyPage(p, r);
        return PageDto.from(pages.save(p));
    }

    @Transactional
    public PageDto updatePage(Long id, StaticPageRequest r) {
        StaticPage p = pages.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Page", id));
        applyPage(p, r);
        return PageDto.from(pages.save(p));
    }

    @Transactional
    public void deletePage(Long id) {
        if (!pages.existsById(id)) throw ResourceNotFoundException.of("Page", id);
        pages.deleteById(id);
    }

    private void applyPage(StaticPage p, StaticPageRequest r) {
        Long selfId = p.getId();
        boolean hasSlug = r.slug() != null && !r.slug().isBlank();
        if (selfId == null || (hasSlug && !SlugUtil.slugify(r.slug()).equals(p.getSlug()))) {
            p.setSlug(SlugUtil.unique(hasSlug ? r.slug() : r.title(),
                    s -> selfId == null ? pages.existsBySlug(s) : pages.existsBySlugAndIdNot(s, selfId)));
        }
        p.setTitle(r.title().trim());
        p.setContent(r.content());
        p.setPublished(r.published() == null || r.published());
    }
}
