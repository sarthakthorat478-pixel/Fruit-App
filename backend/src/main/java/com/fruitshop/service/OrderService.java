package com.fruitshop.service;

import com.fruitshop.dto.OrderResponse;
import com.fruitshop.dto.PlaceOrderRequest;
import com.fruitshop.exception.BadRequestException;
import com.fruitshop.exception.ResourceNotFoundException;
import com.fruitshop.model.Address;
import com.fruitshop.model.CartItem;
import com.fruitshop.model.Coupon;
import com.fruitshop.model.Fruit;
import com.fruitshop.model.NotificationType;
import com.fruitshop.model.Order;
import com.fruitshop.model.OrderItem;
import com.fruitshop.model.OrderStatus;
import com.fruitshop.model.Payment;
import com.fruitshop.model.PaymentMethod;
import com.fruitshop.model.PaymentStatus;
import com.fruitshop.repository.CartItemRepository;
import com.fruitshop.repository.CouponRepository;
import com.fruitshop.repository.FruitRepository;
import com.fruitshop.repository.OrderRepository;
import com.fruitshop.repository.PaymentRepository;
import com.fruitshop.security.CurrentUserProvider;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final FruitRepository fruitRepository;
    private final PaymentRepository paymentRepository;
    private final CouponRepository couponRepository;
    private final CouponService couponService;
    private final AddressService addressService;
    private final CurrentUserProvider currentUserProvider;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final EmailService emailService;

    @Value("${app.order.delivery-fee:40.00}")
    private BigDecimal deliveryFee;

    @Value("${app.order.free-delivery-threshold:500.00}")
    private BigDecimal freeDeliveryThreshold;

    public OrderService(OrderRepository orderRepository,
                        CartItemRepository cartItemRepository,
                        FruitRepository fruitRepository,
                        PaymentRepository paymentRepository,
                        CouponRepository couponRepository,
                        CouponService couponService,
                        AddressService addressService,
                        CurrentUserProvider currentUserProvider,
                        NotificationService notificationService,
                        AuditService auditService,
                        EmailService emailService) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.fruitRepository = fruitRepository;
        this.paymentRepository = paymentRepository;
        this.couponRepository = couponRepository;
        this.couponService = couponService;
        this.addressService = addressService;
        this.currentUserProvider = currentUserProvider;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.emailService = emailService;
    }

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest req) {
        var user = currentUserProvider.getCurrentUser();
        List<CartItem> cartItems = cartItemRepository.findByUserAndSavedForLaterFalse(user);
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Your cart is empty");
        }

        Address address = addressService.findOwnedEntity(req.addressId());

        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber(generateOrderNumber());
        order.setPaymentMethod(parsePaymentMethod(req.paymentMethod()));
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);

        order.setShippingName(address.getFullName());
        order.setShippingMobile(address.getMobile());
        order.setShippingLine1(address.getLine1());
        order.setShippingLine2(address.getLine2());
        order.setShippingCity(address.getCity());
        order.setShippingState(address.getState());
        order.setShippingPincode(address.getPincode());
        order.setShippingCountry(address.getCountry());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem ci : cartItems) {
            Fruit fruit = ci.getFruit();
            if (ci.getQuantityKg().compareTo(fruit.getStockQuantity()) > 0) {
                throw new BadRequestException("Not enough stock for " + fruit.getName()
                        + " (available " + fruit.getStockQuantity() + " kg)");
            }
            OrderItem oi = new OrderItem(fruit, fruit.getPricePerKg(), ci.getQuantityKg());
            order.addItem(oi);
            subtotal = subtotal.add(oi.getLineTotal());

            fruit.setStockQuantity(fruit.getStockQuantity().subtract(ci.getQuantityKg()));
            fruit.setAvailableQuantity(fruit.getStockQuantity());
            fruit.setSoldCount(fruit.getSoldCount()
                    + Math.max(1, ci.getQuantityKg().setScale(0, RoundingMode.HALF_UP).longValue()));
            fruitRepository.save(fruit);
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        BigDecimal discount = BigDecimal.ZERO;
        if (req.couponCode() != null && !req.couponCode().isBlank()) {
            Coupon coupon = couponService.validate(req.couponCode(), subtotal);
            discount = couponService.computeDiscount(coupon, subtotal);
            order.setCouponCode(coupon.getCode());
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponRepository.save(coupon);
        }

        BigDecimal afterDiscount = subtotal.subtract(discount);
        BigDecimal fee = afterDiscount.compareTo(freeDeliveryThreshold) >= 0 ? BigDecimal.ZERO : deliveryFee;

        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setDeliveryFee(fee);
        order.setTotalAmount(afterDiscount.add(fee).setScale(2, RoundingMode.HALF_UP));

        Order saved = orderRepository.save(order);

        // Payment record.
        Payment payment = new Payment();
        payment.setOrderId(saved.getId());
        payment.setUserId(user.getId());
        payment.setUserEmail(user.getEmail());
        payment.setMethod(saved.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(saved.getTotalAmount());
        payment.setCurrency("INR");
        paymentRepository.save(payment);

        // COD orders are confirmed immediately.
        if (saved.getPaymentMethod() == PaymentMethod.COD) {
            saved.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(saved);
        }

        cartItemRepository.deleteByUserAndSavedForLaterFalse(user);

        notificationService.notify(user.getId(), "Order placed 🧺",
                "Your order " + saved.getOrderNumber() + " has been placed successfully.",
                NotificationType.ORDER);
        auditService.log("PLACE_ORDER", "Order", saved.getId(), "total=" + saved.getTotalAmount());

        // COD orders are confirmed right away -> email the confirmation now. Online orders
        // are confirmed after payment verification, where their confirmation email is sent.
        if (saved.getPaymentMethod() == PaymentMethod.COD) {
            emailService.sendOrderConfirmation(saved);
        }

        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {
        return orderRepository.findByUserOrderByPlacedAtDesc(currentUserProvider.getCurrentUser())
                .stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByPlacedAtDesc().stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        return OrderResponse.from(findAccessible(id));
    }

    @Transactional
    public OrderResponse updateStatus(Long id, String statusValue, String adminNote) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        OrderStatus newStatus = parseStatus(statusValue);

        if (newStatus == OrderStatus.CANCELLED && order.getStatus() != OrderStatus.CANCELLED) {
            restock(order);
        }
        boolean nowCancelled = newStatus == OrderStatus.CANCELLED && order.getStatus() != OrderStatus.CANCELLED;
        order.setStatus(newStatus);
        if (adminNote != null) {
            order.setAdminNote(adminNote);
        }
        if (newStatus == OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
            order.setPaymentStatus(PaymentStatus.PAID);
            markPaymentsPaid(order.getId());
        }
        Order saved = orderRepository.save(order);
        notificationService.notify(order.getUser().getId(), "Order update 📦",
                "Order " + order.getOrderNumber() + " is now " + newStatus.name().toLowerCase().replace('_', ' ') + ".",
                NotificationType.ORDER);
        auditService.log("UPDATE_ORDER_STATUS", "Order", id, newStatus.name());
        if (nowCancelled) {
            emailService.sendOrderCancellation(saved);
        }
        return OrderResponse.from(saved);
    }

    @Transactional
    public OrderResponse cancelMyOrder(Long id) {
        Order order = findAccessible(id);
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new BadRequestException("Only pending or confirmed orders can be cancelled");
        }
        restock(order);
        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);
        notificationService.notify(order.getUser().getId(), "Order cancelled",
                "Order " + order.getOrderNumber() + " has been cancelled.", NotificationType.ORDER);
        emailService.sendOrderCancellation(saved);
        return OrderResponse.from(saved);
    }

    // ===== helpers =====

    private void markPaymentsPaid(Long orderId) {
        for (Payment p : paymentRepository.findByOrderId(orderId)) {
            if (p.getStatus() != PaymentStatus.PAID) {
                p.setStatus(PaymentStatus.PAID);
                p.setPaidAt(LocalDateTime.now());
                paymentRepository.save(p);
            }
        }
    }

    private void restock(Order order) {
        for (OrderItem item : order.getItems()) {
            Fruit fruit = item.getFruit();
            if (fruit != null) {
                fruit.setStockQuantity(fruit.getStockQuantity().add(item.getQuantityKg()));
                fruit.setAvailableQuantity(fruit.getStockQuantity());
                fruitRepository.save(fruit);
            }
        }
    }

    private Order findAccessible(Long id) {
        var user = currentUserProvider.getCurrentUser();
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        boolean isAdmin = user.getRoles().stream().anyMatch(r -> r.getName().equals("ADMIN"));
        if (!isAdmin && !order.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Order not found");
        }
        return order;
    }

    private String generateOrderNumber() {
        return "FS" + System.currentTimeMillis() + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
    }

    private OrderStatus parseStatus(String value) {
        try {
            return OrderStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid order status: " + value);
        }
    }

    private PaymentMethod parsePaymentMethod(String value) {
        if (value == null || value.isBlank()) {
            return PaymentMethod.COD;
        }
        try {
            return PaymentMethod.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid payment method: " + value);
        }
    }
}
