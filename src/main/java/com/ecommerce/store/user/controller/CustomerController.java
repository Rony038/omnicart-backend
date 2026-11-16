package com.ecommerce.store.user.controller;

import com.ecommerce.store.product.dto.ProductSummaryDto;
import com.ecommerce.store.review.dto.ReviewDto;
import com.ecommerce.store.review.dto.ReviewRequest;
import com.ecommerce.store.review.service.ReviewService;
import com.ecommerce.store.user.repository.UserRepository;
import com.ecommerce.store.wishlist.service.WishlistService;
import com.ecommerce.store.common.dto.PageResponse;
import com.ecommerce.store.order.dto.OrderDtos.OrderDto;
import com.ecommerce.store.order.service.OrderService;
import com.ecommerce.store.user.service.AuthService;
import com.ecommerce.store.user.dto.UserDtos.*;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Endpoints for a logged-in customer. */
@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final AuthService auth;
    private final OrderService orders;
    private final WishlistService wishlistService;
    private final ReviewService reviews;
    private final UserRepository userRepository;


    @GetMapping("/profile")
    public UserDto profile() {
        return auth.profile();
    }

    @PutMapping("/profile")
    public UserDto updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return auth.updateProfile(request);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        auth.changePassword(request);
    }

    @GetMapping("/orders")
    public PageResponse<OrderDto> myOrders(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return orders.myOrders(page, size);
    }

    @GetMapping("/orders/{orderNumber}")
    public OrderDto myOrder(@PathVariable String orderNumber) {
        return orders.myOrder(orderNumber);
    }

    @PostMapping("/orders/{orderNumber}/cancel")
    public OrderDto cancel(@PathVariable String orderNumber) {
        return orders.cancelMyOrder(orderNumber);
    }

    @GetMapping("/wishlist")
    public List<ProductSummaryDto> wishlist() {
        return wishlistService.list();
    }

    @PostMapping("/wishlist/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addToWishlist(@PathVariable Long productId) {
        wishlistService.add(productId);
    }

    @DeleteMapping("/wishlist/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromWishlist(@PathVariable Long productId) {
        wishlistService.remove(productId);
    }

    @PostMapping("/products/{productId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto review(@PathVariable Long productId, @Valid @RequestBody ReviewRequest request) {
        return reviews.submit(productId, request);
    }

}
