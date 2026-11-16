package com.ecommerce.store.order.controller;

import com.ecommerce.store.common.dto.PageResponse;
import com.ecommerce.store.order.dto.OrderDtos.OrderDto;
import com.ecommerce.store.order.dto.OrderDtos.UpdateStatusRequest;
import com.ecommerce.store.order.service.OrderService;
import com.ecommerce.store.order.enums.OrderStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orders;

    @GetMapping
    public PageResponse<OrderDto> list(@RequestParam(required = false) OrderStatus status,
                                       @RequestParam(required = false) String q,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        return orders.adminList(status, q, page, size);
    }

    @GetMapping("/{id}")
    public OrderDto get(@PathVariable Long id) {
        return orders.adminGet(id);
    }

    @PatchMapping("/{id}/status")
    public OrderDto updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        return orders.updateStatus(id, request);
    }
}
