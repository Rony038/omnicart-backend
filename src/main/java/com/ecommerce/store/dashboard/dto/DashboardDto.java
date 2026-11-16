package com.ecommerce.store.dashboard.dto;

import com.ecommerce.store.order.dto.OrderDtos;

import java.math.BigDecimal;
import java.util.List;

public record DashboardDto(long totalOrders, long pendingOrders, long todayOrders, BigDecimal totalSales,
                           BigDecimal deliveredRevenue, long totalProducts, long lowStockProducts,
                           long totalCustomers, long pendingReviews, List<OrderDtos.OrderDto> recentOrders) {}
