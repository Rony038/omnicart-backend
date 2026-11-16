package com.ecommerce.store.order.repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.ecommerce.store.order.entity.Order;
import com.ecommerce.store.order.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    Optional<Order> findByOrderNumber(String orderNumber);

    Optional<Order> findByOrderNumberAndPhone(String orderNumber, String phone);

    boolean existsByOrderNumber(String orderNumber);

    Page<Order> findByUserId(Long userId, Pageable pageable);

    long countByStatus(OrderStatus status);

    long countByCreatedAtGreaterThanEqual(Instant from);

    List<Order> findTop5ByOrderByCreatedAtDesc();

    @Query("select sum(o.total) from Order o where o.status in :statuses")
    BigDecimal sumTotalByStatusIn(@Param("statuses") Collection<OrderStatus> statuses);
}
