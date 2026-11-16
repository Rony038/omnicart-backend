package com.ecommerce.store.order.service;

import com.ecommerce.store.product.entity.Product;
import com.ecommerce.store.product.entity.ProductImage;
import com.ecommerce.store.product.repository.ProductRepository;
import com.ecommerce.store.common.exception.BadRequestException;
import com.ecommerce.store.common.dto.PageResponse;
import com.ecommerce.store.common.exception.ResourceNotFoundException;
import com.ecommerce.store.order.entity.Order;
import com.ecommerce.store.order.entity.OrderItem;
import com.ecommerce.store.order.entity.OrderStatusHistory;
import com.ecommerce.store.order.enums.OrderStatus;
import com.ecommerce.store.order.repository.OrderRepository;
import com.ecommerce.store.setting.service.SettingService;
import com.ecommerce.store.order.dto.OrderDtos.*;
import com.ecommerce.store.payment.gateway.PaymentGateway.PaymentResult;
import com.ecommerce.store.payment.enums.PaymentMethod;
import com.ecommerce.store.payment.service.PaymentService;
import com.ecommerce.store.user.service.CurrentUser;
import com.ecommerce.store.user.entity.User;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = new EnumMap<>(OrderStatus.class);

    static {
        ALLOWED.put(OrderStatus.PENDING, EnumSet.of(OrderStatus.CONFIRMED, OrderStatus.PROCESSING,
                OrderStatus.SHIPPED, OrderStatus.CANCELLED));
        ALLOWED.put(OrderStatus.CONFIRMED, EnumSet.of(OrderStatus.PROCESSING, OrderStatus.SHIPPED,
                OrderStatus.CANCELLED));
        ALLOWED.put(OrderStatus.PROCESSING, EnumSet.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED));
        ALLOWED.put(OrderStatus.SHIPPED, EnumSet.of(OrderStatus.DELIVERED, OrderStatus.RETURNED,
                OrderStatus.CANCELLED));
        ALLOWED.put(OrderStatus.DELIVERED, EnumSet.of(OrderStatus.RETURNED));
    }

    private final OrderRepository orders;
    private final ProductRepository products;
    private final SettingService settings;
    private final PaymentService payments;
    private final CurrentUser currentUser;

    // ---------- checkout (guest or logged-in) ----------
    @Transactional
    public OrderDto placeOrder(CreateOrderRequest req) {
        Map<Long, Integer> qty = new TreeMap<>();
        for (OrderItemRequest i : req.items()) qty.merge(i.productId(), i.quantity(), Integer::sum);

        List<Product> found = products.findAllByIdForUpdate(qty.keySet());
        if (found.size() != qty.size()) {
            throw new BadRequestException("One or more products are no longer available");
        }

        Order o = new Order();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Product p : found) {
            int q = qty.get(p.getId());
            if (!p.isActive()) throw new BadRequestException(p.getName() + " is no longer available");
            if (p.getStockQuantity() < q) {
                throw new BadRequestException(p.getStockQuantity() <= 0
                        ? p.getName() + " is out of stock"
                        : "Only " + p.getStockQuantity() + " unit(s) of " + p.getName() + " left in stock");
            }
            OrderItem it = new OrderItem();
            it.setOrder(o);
            it.setProductId(p.getId());
            it.setProductName(p.getName());
            it.setSku(p.getSku());
            List<ProductImage> imgs = p.getImages();
            it.setImageUrl(imgs.isEmpty() ? null : imgs.get(0).getUrl());
            it.setUnitPrice(p.getCurrentPrice());
            it.setQuantity(q);
            it.setLineTotal(p.getCurrentPrice().multiply(BigDecimal.valueOf(q)));
            o.getItems().add(it);
            subtotal = subtotal.add(it.getLineTotal());

            p.setStockQuantity(p.getStockQuantity() - q);
            p.setSoldCount(p.getSoldCount() + q);
        }

        BigDecimal delivery = settings.deliveryCharge(req.deliveryZone(), subtotal);
        o.setOrderNumber(generateOrderNumber());
        currentUser.find().ifPresent(o::setUser);
        o.setCustomerName(req.customerName().trim());
        o.setPhone(normalizePhone(req.phone()));
        o.setEmail(req.email() == null || req.email().isBlank() ? null : req.email().trim());
        o.setShippingAddress(req.shippingAddress().trim());
        o.setDistrict(req.district().trim());
        o.setArea(req.area());
        o.setDeliveryZone(req.deliveryZone());
        o.setNote(req.note());
        o.setSubtotal(subtotal);
        o.setDeliveryCharge(delivery);
        o.setTotal(subtotal.add(delivery));
        o.setPaymentMethod(req.paymentMethod() == null ? PaymentMethod.COD : req.paymentMethod());

        PaymentResult result = payments.initiate(o);
        o.setPaymentStatus(result.status());
        o.setStatus(OrderStatus.PENDING);
        addHistory(o, OrderStatus.PENDING, "Order placed");
        return toDto(orders.save(o));
    }

    @Transactional(readOnly = true)
    public CartDto validateCart(List<OrderItemRequest> items) {
        Map<Long, Integer> qty = new LinkedHashMap<>();
        for (OrderItemRequest i : items) qty.merge(i.productId(), i.quantity(), Integer::sum);
        Map<Long, Product> byId = new HashMap<>();
        products.findAllById(qty.keySet()).forEach(p -> byId.put(p.getId(), p));

        List<CartLineDto> lines = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (var e : qty.entrySet()) {
            Product p = byId.get(e.getKey());
            if (p == null || !p.isActive()) {
                lines.add(new CartLineDto(e.getKey(), null, null, null, BigDecimal.ZERO, e.getValue(), 0, false,
                        BigDecimal.ZERO));
                continue;
            }
            boolean ok = p.getStockQuantity() >= e.getValue();
            BigDecimal line = p.getCurrentPrice().multiply(BigDecimal.valueOf(e.getValue()));
            if (ok) subtotal = subtotal.add(line);
            lines.add(new CartLineDto(p.getId(), p.getName(), p.getSlug(),
                    p.getImages().isEmpty() ? null : p.getImages().get(0).getUrl(),
                    p.getCurrentPrice(), e.getValue(), p.getStockQuantity(), ok, line));
        }
        return new CartDto(lines, subtotal);
    }

    @Transactional(readOnly = true)
    public OrderDto track(String orderNumber, String phone) {
        return orders.findByOrderNumberAndPhone(orderNumber.trim().toUpperCase(), normalizePhone(phone))
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("No order found for that order number and phone"));
    }

    // ---------- customer ----------
    @Transactional(readOnly = true)
    public PageResponse<OrderDto> myOrders(int page, int size) {
        User u = currentUser.require();
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(orders.findByUserId(u.getId(), pageable).map(this::toDto));
    }

    @Transactional(readOnly = true)
    public OrderDto myOrder(String orderNumber) {
        return toDto(ownedOrder(orderNumber));
    }

    @Transactional
    public OrderDto cancelMyOrder(String orderNumber) {
        Order o = ownedOrder(orderNumber);
        if (o.getStatus() != OrderStatus.PENDING) {
            throw new BadRequestException("Only pending orders can be cancelled. Please contact support.");
        }
        return toDto(changeStatus(o, OrderStatus.CANCELLED, "Cancelled by customer"));
    }

    private Order ownedOrder(String orderNumber) {
        User u = currentUser.require();
        Order o = orders.findByOrderNumber(orderNumber)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", orderNumber));
        if (o.getUser() == null || !o.getUser().getId().equals(u.getId())) {
            throw ResourceNotFoundException.of("Order", orderNumber);
        }
        return o;
    }

    // ---------- admin ----------
    @Transactional(readOnly = true)
    public PageResponse<OrderDto> adminList(OrderStatus status, String q, int page, int size) {
        Specification<Order> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (status != null) ps.add(cb.equal(root.get("status"), status));
            if (q != null && !q.isBlank()) {
                String term = q.trim();
                String like = "%" + term.toLowerCase() + "%";
                ps.add(cb.or(
                        cb.like(cb.lower(root.get("orderNumber")), like),
                        cb.like(cb.lower(root.get("customerName")), like),
                        cb.like(root.get("phone"), "%" + term + "%")));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(orders.findAll(spec, pageable).map(this::toDto));
    }

    @Transactional(readOnly = true)
    public OrderDto adminGet(Long id) {
        return toDto(orders.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Order", id)));
    }

    @Transactional
    public OrderDto updateStatus(Long id, UpdateStatusRequest r) {
        Order o = orders.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Order", id));
        return toDto(changeStatus(o, r.status(), r.note()));
    }

    // ---------- internals ----------
    private Order changeStatus(Order o, OrderStatus to, String note) {
        OrderStatus from = o.getStatus();
        if (from == to) throw new BadRequestException("Order is already " + to);
        if (!ALLOWED.getOrDefault(from, Set.of()).contains(to)) {
            throw new BadRequestException("Cannot change an order from " + from + " to " + to);
        }
        if (to == OrderStatus.CANCELLED || to == OrderStatus.RETURNED) restock(o);
        o.setStatus(to);
        payments.onOrderStatusChanged(o, to);
        addHistory(o, to, note);
        return orders.save(o);
    }

    private void restock(Order o) {
        for (OrderItem it : o.getItems()) {
            if (it.getProductId() == null) continue;
            products.findById(it.getProductId()).ifPresent(p -> {
                p.setStockQuantity(p.getStockQuantity() + it.getQuantity());
                p.setSoldCount(Math.max(0, p.getSoldCount() - it.getQuantity()));
            });
        }
    }

    private void addHistory(Order o, OrderStatus status, String note) {
        OrderStatusHistory h = new OrderStatusHistory();
        h.setOrder(o);
        h.setStatus(status);
        h.setNote(note);
        o.getHistory().add(h);
    }

    private String generateOrderNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        String number;
        do {
            number = "ORD" + date + String.format("%05d", ThreadLocalRandom.current().nextInt(100000));
        } while (orders.existsByOrderNumber(number));
        return number;
    }

    /** Stores phones as 01XXXXXXXXX regardless of +88 / 88 prefixes. */
    private String normalizePhone(String phone) {
        String p = phone.trim().replace(" ", "").replace("-", "");
        if (p.startsWith("+88")) p = p.substring(3);
        else if (p.startsWith("88") && p.length() == 13) p = p.substring(2);
        return p;
    }

    private OrderDto toDto(Order o) {
        return new OrderDto(o.getId(), o.getOrderNumber(), o.getStatus(), o.getPaymentMethod(),
                o.getPaymentStatus(), o.getCustomerName(), o.getPhone(), o.getEmail(), o.getShippingAddress(),
                o.getDistrict(), o.getArea(), o.getDeliveryZone(), o.getNote(), o.getSubtotal(),
                o.getDeliveryCharge(), o.getTotal(), o.getCreatedAt(),
                o.getItems().stream().map(i -> new OrderItemDto(i.getProductId(), i.getProductName(), i.getSku(),
                        i.getImageUrl(), i.getUnitPrice(), i.getQuantity(), i.getLineTotal())).toList(),
                o.getHistory().stream().map(h -> new OrderHistoryDto(h.getStatus(), h.getNote(), h.getCreatedAt())).toList());
    }
}
