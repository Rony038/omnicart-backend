package com.ecommerce.store.payment.gateway;

import com.ecommerce.store.order.entity.Order;
import com.ecommerce.store.order.enums.OrderStatus;
import com.ecommerce.store.payment.enums.PaymentMethod;
import com.ecommerce.store.payment.enums.PaymentStatus;

/**
 * Implement this interface (and add a value to PaymentMethod) to plug in bKash, Nagad, SSLCommerz, etc.
 * Spring discovers every implementation automatically.
 */
public interface PaymentGateway {

    PaymentMethod method();

    /** Called when an order is placed. A gateway may return a redirect URL for online payment. */
    PaymentResult initiate(Order order);

    /** Called whenever an admin changes the order status (e.g. mark COD as paid on delivery). */
    default void onOrderStatusChanged(Order order, OrderStatus newStatus) {}

    record PaymentResult(PaymentStatus status, String redirectUrl, String transactionRef) {}
}
