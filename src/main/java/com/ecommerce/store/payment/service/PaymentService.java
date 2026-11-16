package com.ecommerce.store.payment.service;

import com.ecommerce.store.common.exception.BadRequestException;
import com.ecommerce.store.order.entity.Order;
import com.ecommerce.store.order.enums.OrderStatus;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.ecommerce.store.payment.enums.PaymentMethod;
import com.ecommerce.store.payment.gateway.PaymentGateway;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final Map<PaymentMethod, PaymentGateway> gateways = new EnumMap<>(PaymentMethod.class);

    public PaymentService(List<PaymentGateway> all) {
        all.forEach(g -> gateways.put(g.method(), g));
    }

    public List<PaymentMethod> availableMethods() {
        return List.copyOf(gateways.keySet());
    }

    public PaymentGateway.PaymentResult initiate(Order order) {
        return gateway(order.getPaymentMethod()).initiate(order);
    }

    public void onOrderStatusChanged(Order order, OrderStatus status) {
        gateway(order.getPaymentMethod()).onOrderStatusChanged(order, status);
    }

    private PaymentGateway gateway(PaymentMethod method) {
        PaymentGateway g = gateways.get(method);
        if (g == null) throw new BadRequestException("Payment method not supported: " + method);
        return g;
    }
}
