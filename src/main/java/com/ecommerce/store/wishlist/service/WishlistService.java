package com.ecommerce.store.wishlist.service;

import com.ecommerce.store.product.dto.ProductSummaryDto;
import com.ecommerce.store.product.entity.Product;
import com.ecommerce.store.product.mapper.ProductMapper;
import com.ecommerce.store.product.repository.ProductRepository;
import com.ecommerce.store.common.exception.ResourceNotFoundException;
import com.ecommerce.store.user.service.CurrentUser;
import com.ecommerce.store.user.entity.User;
import java.util.List;

import com.ecommerce.store.wishlist.entity.WishlistItem;
import com.ecommerce.store.wishlist.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlist;
    private final ProductRepository products;
    private final ProductMapper mapper;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<ProductSummaryDto> list() {
        User u = currentUser.require();
        return wishlist.findByUserIdOrderByCreatedAtDesc(u.getId()).stream()
                .map(w -> mapper.toSummary(w.getProduct())).toList();
    }

    @Transactional
    public void add(Long productId) {
        User u = currentUser.require();
        if (wishlist.existsByUserIdAndProductId(u.getId(), productId)) return;
        Product p = products.findById(productId)
                .orElseThrow(() -> ResourceNotFoundException.of("Product", productId));
        WishlistItem w = new WishlistItem();
        w.setUser(u);
        w.setProduct(p);
        wishlist.save(w);
    }

    @Transactional
    public void remove(Long productId) {
        User u = currentUser.require();
        wishlist.findByUserIdAndProductId(u.getId(), productId).ifPresent(wishlist::delete);
    }
}
