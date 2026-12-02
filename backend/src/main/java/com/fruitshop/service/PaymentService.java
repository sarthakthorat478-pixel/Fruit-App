package com.fruitshop.service;

import com.fruitshop.dto.OrderResponse;
import com.fruitshop.dto.PaymentResponse;
import com.fruitshop.dto.RazorpayOrderResponse;
import com.fruitshop.dto.VerifyPaymentRequest;
import com.fruitshop.exception.BadRequestException;
import com.fruitshop.exception.ResourceNotFoundException;
import com.fruitshop.model.NotificationType;
import com.fruitshop.model.Order;
import com.fruitshop.model.OrderStatus;
import com.fruitshop.model.Payment;
import com.fruitshop.model.PaymentStatus;
import com.fruitshop.repository.OrderRepository;
import com.fruitshop.repository.PaymentRepository;
import com.fruitshop.security.CurrentUserProvider;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final CurrentUserProvider currentUserProvider;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final RazorpayClient razorpayClient;

    @Value("${app.razorpay.enabled:false}")
    private boolean razorpayEnabled;

    @Value("${app.razorpay.key-id:}")
    private String razorpayKeyId;

    @Value("${app.razorpay.key-secret:}")
    private String razorpayKeySecret;

    @Value("${app.razorpay.currency:INR}")
    private String currency;

    public PaymentService(OrderRepository orderRepository,
                          PaymentRepository paymentRepository,
                          CurrentUserProvider currentUserProvider,
                          NotificationService notificationService,
                          EmailService emailService,
                          RazorpayClient razorpayClient) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.currentUserProvider = currentUserProvider;
        this.notificationService = notificationService;
        this.emailService = emailService;
        this.razorpayClient = razorpayClient;
    }

    /** True when real Razorpay is configured; otherwise we fall back to a mock flow. */
    private boolean isMock() {
        return !razorpayEnabled || razorpayKeyId == null || razorpayKeyId.isBlank();
    }

    /** Create a Razorpay order (real when keys are configured, mock otherwise) so the frontend can open checkout. */
    @Transactional
    public RazorpayOrderResponse createRazorpayOrder(Long orderId) {
        Order order = findOwned(orderId);
        boolean mock = isMock();

        String rpOrderId;
        if (mock) {
            rpOrderId = "order_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
        } else {
            try {
                // Razorpay expects the amount in the smallest currency unit (paise for INR).
                int amountInPaise = order.getTotalAmount()
                        .multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValueExact();
                JSONObject orderRequest = new JSONObject();
                orderRequest.put("amount", amountInPaise);
                orderRequest.put("currency", currency);
                orderRequest.put("receipt", order.getOrderNumber());
                com.razorpay.Order rpOrder = razorpayClient.orders.create(orderRequest);
                rpOrderId = rpOrder.get("id");
            } catch (Exception e) {
                log.error("Razorpay order creation failed for order {}: {}", orderId, e.getMessage());
                throw new BadRequestException("Could not start the online payment. Please try again.");
            }
        }

        List<Payment> payments = paymentRepository.findByOrderId(orderId);
        Payment payment = payments.isEmpty() ? new Payment() : payments.get(0);
        if (payment.getId() == null) {
            payment.setOrderId(orderId);
            payment.setUserId(order.getUser().getId());
            payment.setUserEmail(order.getUser().getEmail());
            payment.setMethod(order.getPaymentMethod());
            payment.setAmount(order.getTotalAmount());
            payment.setCurrency(currency);
        }
        payment.setRazorpayOrderId(rpOrderId);
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        return new RazorpayOrderResponse(rpOrderId, mock ? "mock_key" : razorpayKeyId,
                order.getTotalAmount(), currency, mock, orderId);
    }

    /** Verify a payment signature (mock accepts any) and mark the order paid + confirmed. */
    @Transactional
    public OrderResponse verifyPayment(VerifyPaymentRequest req) {
        Order order = findOwned(req.orderId());

        // In real mode, the Razorpay signature must validate against our key secret.
        if (!isMock()) {
            try {
                JSONObject attributes = new JSONObject();
                attributes.put("razorpay_order_id", req.razorpayOrderId());
                attributes.put("razorpay_payment_id", req.razorpayPaymentId());
                attributes.put("razorpay_signature", req.razorpaySignature());
                if (!Utils.verifyPaymentSignature(attributes, razorpayKeySecret)) {
                    throw new BadRequestException("Payment verification failed");
                }
            } catch (BadRequestException e) {
                throw e;
            } catch (Exception e) {
                log.error("Razorpay signature verification error for order {}: {}", req.orderId(), e.getMessage());
                throw new BadRequestException("Payment verification failed");
            }
        }

        List<Payment> payments = paymentRepository.findByOrderId(order.getId());
        Payment payment = payments.isEmpty() ? new Payment() : payments.get(0);
        if (payment.getId() == null) {
            payment.setOrderId(order.getId());
            payment.setUserId(order.getUser().getId());
            payment.setUserEmail(order.getUser().getEmail());
            payment.setMethod(order.getPaymentMethod());
            payment.setAmount(order.getTotalAmount());
            payment.setCurrency(currency);
        }
        payment.setRazorpayOrderId(req.razorpayOrderId());
        payment.setRazorpayPaymentId(req.razorpayPaymentId() != null ? req.razorpayPaymentId()
                : "pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14));
        payment.setRazorpaySignature(req.razorpaySignature());
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        order.setPaymentStatus(PaymentStatus.PAID);
        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.CONFIRMED);
        }
        Order saved = orderRepository.save(order);

        notificationService.notify(order.getUser().getId(), "Payment received ✅",
                "Payment for order " + order.getOrderNumber() + " was successful.", NotificationType.ORDER);
        // Order is now paid + confirmed -> send the confirmation email (best-effort).
        emailService.sendOrderConfirmation(saved);
        return OrderResponse.from(saved);
    }

    public List<PaymentResponse> myPayments() {
        Long uid = currentUserProvider.getCurrentUser().getId();
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(uid)
                .stream().map(PaymentResponse::from).toList();
    }

    public List<PaymentResponse> allPayments() {
        return paymentRepository.findAll().stream().map(PaymentResponse::from).toList();
    }

    private Order findOwned(Long orderId) {
        var user = currentUserProvider.getCurrentUser();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Order not found");
        }
        return order;
    }
}
