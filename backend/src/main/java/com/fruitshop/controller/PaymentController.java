package com.fruitshop.controller;

import com.fruitshop.dto.OrderResponse;
import com.fruitshop.dto.PaymentResponse;
import com.fruitshop.dto.RazorpayOrderResponse;
import com.fruitshop.dto.VerifyPaymentRequest;
import com.fruitshop.service.PaymentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/api/payments/razorpay/{orderId}")
    public RazorpayOrderResponse createRazorpayOrder(@PathVariable Long orderId) {
        return paymentService.createRazorpayOrder(orderId);
    }

    @PostMapping("/api/payments/verify")
    public OrderResponse verify(@Valid @RequestBody VerifyPaymentRequest req) {
        return paymentService.verifyPayment(req);
    }

    @GetMapping("/api/payments")
    public List<PaymentResponse> myPayments() {
        return paymentService.myPayments();
    }

    @GetMapping("/api/admin/payments")
    public List<PaymentResponse> allPayments() {
        return paymentService.allPayments();
    }
}
