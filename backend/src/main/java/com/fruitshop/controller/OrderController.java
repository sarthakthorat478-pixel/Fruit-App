package com.fruitshop.controller;

import com.fruitshop.dto.OrderResponse;
import com.fruitshop.dto.PlaceOrderRequest;
import com.fruitshop.dto.UpdateOrderStatusRequest;
import com.fruitshop.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ===== User =====

    @PostMapping("/api/orders")
    public ResponseEntity<OrderResponse> place(@Valid @RequestBody PlaceOrderRequest req) {
        return ResponseEntity.ok(orderService.placeOrder(req));
    }

    @GetMapping("/api/orders")
    public List<OrderResponse> myOrders() {
        return orderService.getMyOrders();
    }

    @GetMapping("/api/orders/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return orderService.getOrder(id);
    }

    @PutMapping("/api/orders/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id) {
        return orderService.cancelMyOrder(id);
    }

    // ===== Admin =====

    @GetMapping("/api/admin/orders")
    public List<OrderResponse> allOrders() {
        return orderService.getAllOrders();
    }

    @PutMapping("/api/admin/orders/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest req) {
        return orderService.updateStatus(id, req.status(), req.adminNote());
    }
}
