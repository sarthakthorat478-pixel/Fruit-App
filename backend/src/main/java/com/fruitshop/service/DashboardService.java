package com.fruitshop.service;

import com.fruitshop.dto.AdminDashboardResponse;
import com.fruitshop.dto.NameValue;
import com.fruitshop.dto.OrderResponse;
import com.fruitshop.dto.UserDashboardResponse;
import com.fruitshop.model.Fruit;
import com.fruitshop.model.Order;
import com.fruitshop.model.OrderStatus;
import com.fruitshop.model.User;
import com.fruitshop.repository.CartItemRepository;
import com.fruitshop.repository.FruitRepository;
import com.fruitshop.repository.OrderRepository;
import com.fruitshop.repository.UserRepository;
import com.fruitshop.repository.WishlistItemRepository;
import com.fruitshop.security.CurrentUserProvider;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private static final BigDecimal LOW_STOCK_THRESHOLD = BigDecimal.valueOf(10);
    private static final int RECENT_LIMIT = 6;

    private final OrderRepository orderRepository;
    private final FruitRepository fruitRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final WishlistItemRepository wishlistRepository;
    private final CurrentUserProvider currentUserProvider;

    public DashboardService(OrderRepository orderRepository,
                            FruitRepository fruitRepository,
                            UserRepository userRepository,
                            CartItemRepository cartItemRepository,
                            WishlistItemRepository wishlistRepository,
                            CurrentUserProvider currentUserProvider) {
        this.orderRepository = orderRepository;
        this.fruitRepository = fruitRepository;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
        this.wishlistRepository = wishlistRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse adminDashboard() {
        List<NameValue> ordersByStatus = orderRepository.countGroupedByStatus().stream()
                .map(row -> new NameValue(((OrderStatus) row[0]).name(), (Number) row[1]))
                .toList();

        List<NameValue> topFruits = fruitRepository.findTopSelling(PageRequest.of(0, 5)).stream()
                .filter(f -> f.getSoldCount() > 0)
                .map(f -> new NameValue(f.getName(), f.getSoldCount()))
                .toList();

        List<OrderResponse> recent = orderRepository.findAllByOrderByPlacedAtDesc().stream()
                .limit(RECENT_LIMIT).map(OrderResponse::from).toList();

        return new AdminDashboardResponse(
                fruitRepository.count(),
                orderRepository.count(),
                userRepository.countCustomers(),
                orderRepository.sumRevenue(),
                orderRepository.countByStatus(OrderStatus.PENDING),
                fruitRepository.countByStockQuantityLessThanEqual(LOW_STOCK_THRESHOLD),
                ordersByStatus,
                topFruits,
                recent);
    }

    @Transactional(readOnly = true)
    public UserDashboardResponse userDashboard() {
        User user = currentUserProvider.getCurrentUser();
        List<Order> orders = orderRepository.findByUserOrderByPlacedAtDesc(user);

        long delivered = orders.stream().filter(o -> o.getStatus() == OrderStatus.DELIVERED).count();
        long pending = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PENDING || o.getStatus() == OrderStatus.CONFIRMED)
                .count();

        List<NameValue> byStatus = orders.stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new NameValue(e.getKey().name(), e.getValue()))
                .toList();

        List<OrderResponse> recent = orders.stream().limit(RECENT_LIMIT).map(OrderResponse::from).toList();

        int cartCount = cartItemRepository.findByUserAndSavedForLaterFalse(user).size();
        int wishlistCount = wishlistRepository.findByUserOrderByCreatedAtDesc(user).size();

        return new UserDashboardResponse(
                orders.size(), pending, delivered,
                orderRepository.sumRevenueByUser(user),
                cartCount, wishlistCount, byStatus, recent);
    }
}
