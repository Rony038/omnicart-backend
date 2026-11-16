package com.ecommerce.store.order.controller;

import com.ecommerce.store.order.dto.OrderDtos.*;
import com.ecommerce.store.order.service.OrderService;
import com.ecommerce.store.payment.enums.PaymentMethod;
import com.ecommerce.store.payment.service.PaymentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Checkout works for guests; if a valid Bearer token is sent the order is linked to that customer. */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicOrderController {

    private final OrderService orders;
    private final PaymentService payments;

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto placeOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orders.placeOrder(request);
    }

    @GetMapping("/orders/track")
    public OrderDto track(@RequestParam String orderNumber, @RequestParam String phone) {
        return orders.track(orderNumber, phone);
    }

    /** Re-prices a cart held in the browser (localStorage) with current prices and stock. */
    @PostMapping("/cart/validate")
    public CartDto validateCart(@Valid @RequestBody CartRequest request) {
        return orders.validateCart(request.items());
    }

    @GetMapping("/payment-methods")
    public List<PaymentMethod> paymentMethods() {
        return payments.availableMethods();
    }
}
