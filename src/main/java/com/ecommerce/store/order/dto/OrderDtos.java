package com.ecommerce.store.order.dto;

import com.ecommerce.store.order.enums.DeliveryZone;
import com.ecommerce.store.order.enums.OrderStatus;
import com.ecommerce.store.payment.enums.PaymentMethod;
import com.ecommerce.store.payment.enums.PaymentStatus;
import com.ecommerce.store.user.dto.UserDtos;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class OrderDtos {

    private OrderDtos() {}

    public record OrderItemRequest(@NotNull Long productId, @Min(1) @Max(100) int quantity) {}

    public record CreateOrderRequest(
            @NotBlank @Size(max = 150) String customerName,
            @NotBlank @Pattern(regexp = UserDtos.BD_PHONE, message = "Enter a valid Bangladeshi mobile number") String phone,
            @Email @Size(max = 200) String email,
            @NotBlank @Size(max = 500) String shippingAddress,
            @NotBlank @Size(max = 100) String district,
            @Size(max = 100) String area,
            @NotNull DeliveryZone deliveryZone,
            @Size(max = 1000) String note,
            PaymentMethod paymentMethod,
            @NotEmpty @Valid List<OrderItemRequest> items) {}

    public record OrderItemDto(Long productId, String productName, String sku, String imageUrl,
                               BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {}

    public record OrderHistoryDto(OrderStatus status, String note, Instant at) {}

    public record OrderDto(Long id, String orderNumber, OrderStatus status, PaymentMethod paymentMethod,
                           PaymentStatus paymentStatus, String customerName, String phone, String email,
                           String shippingAddress, String district, String area, DeliveryZone deliveryZone,
                           String note, BigDecimal subtotal, BigDecimal deliveryCharge, BigDecimal total,
                           Instant createdAt, List<OrderItemDto> items, List<OrderHistoryDto> history) {}

    public record UpdateStatusRequest(@NotNull OrderStatus status, @Size(max = 500) String note) {}

    // ---------- cart validation (cart itself lives in the browser) ----------
    public record CartRequest(@NotEmpty @Valid List<OrderItemRequest> items) {}

    public record CartLineDto(Long productId, String name, String slug, String imageUrl, BigDecimal unitPrice,
                              int quantity, int availableStock, boolean available, BigDecimal lineTotal) {}

    public record CartDto(List<CartLineDto> lines, BigDecimal subtotal) {}
}
