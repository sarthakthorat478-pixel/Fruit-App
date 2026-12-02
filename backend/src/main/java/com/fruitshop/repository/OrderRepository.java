package com.fruitshop.repository;

import com.fruitshop.model.Order;
import com.fruitshop.model.OrderStatus;
import com.fruitshop.model.User;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserOrderByPlacedAtDesc(User user);

    List<Order> findAllByOrderByPlacedAtDesc();

    long countByStatus(OrderStatus status);

    long countByUser(User user);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status <> com.fruitshop.model.OrderStatus.CANCELLED")
    BigDecimal sumRevenue();

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.user = :user AND o.status <> com.fruitshop.model.OrderStatus.CANCELLED")
    BigDecimal sumRevenueByUser(User user);

    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> countGroupedByStatus();
}
