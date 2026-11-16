package com.ecommerce.store.dashboard.controller;

import com.ecommerce.store.product.repository.ProductRepository;
import com.ecommerce.store.review.repository.ReviewRepository;
import com.ecommerce.store.dashboard.dto.DashboardDto;
import com.ecommerce.store.order.dto.OrderDtos.OrderDto;
import com.ecommerce.store.order.repository.OrderRepository;
import com.ecommerce.store.order.service.OrderService;
import com.ecommerce.store.order.enums.OrderStatus;
import com.ecommerce.store.user.enums.Role;
import com.ecommerce.store.user.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private static final ZoneId DHAKA = ZoneId.of("Asia/Dhaka");
    private static final int LOW_STOCK_LIMIT = 5;

    private final OrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;
    private final ReviewRepository reviews;
    private final OrderService orderService;


    @GetMapping
    @Transactional(readOnly = true)
    public DashboardDto stats() {
        var startOfToday = LocalDate.now(DHAKA).atStartOfDay(DHAKA).toInstant();
        var notCancelled = EnumSet.complementOf(EnumSet.of(OrderStatus.CANCELLED, OrderStatus.RETURNED));
        List<OrderDto> recent = orders.findTop5ByOrderByCreatedAtDesc().stream()
                .map(o -> orderService.adminGet(o.getId())).toList();
        return new DashboardDto(
                orders.count(),
                orders.countByStatus(OrderStatus.PENDING),
                orders.countByCreatedAtGreaterThanEqual(startOfToday),
                nz(orders.sumTotalByStatusIn(notCancelled)),
                nz(orders.sumTotalByStatusIn(EnumSet.of(OrderStatus.DELIVERED))),
                products.count(),
                products.countByActiveTrueAndStockQuantityLessThanEqual(LOW_STOCK_LIMIT),
                users.countByRole(Role.CUSTOMER),
                reviews.countByApprovedFalse(),
                recent);
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
