package com.ecommerce.store.payment.gateway;

import com.ecommerce.store.order.entity.Order;
import com.ecommerce.store.order.enums.OrderStatus;
import com.ecommerce.store.payment.enums.PaymentMethod;
import com.ecommerce.store.payment.enums.PaymentStatus;
import org.springframework.stereotype.Component;

@Component
public class CashOnDeliveryGateway implements PaymentGateway {

    @Override
    public PaymentMethod method() {
        return PaymentMethod.COD;
    }

    @Override
    public PaymentResult initiate(Order order) {
        return new PaymentResult(PaymentStatus.PENDING, null, null);
    }

    @Override
    public void onOrderStatusChanged(Order order, OrderStatus newStatus) {
        if (newStatus == OrderStatus.DELIVERED) {
            order.setPaymentStatus(PaymentStatus.PAID);
        } else if (newStatus == OrderStatus.RETURNED && order.getPaymentStatus() == PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }
    }
}
