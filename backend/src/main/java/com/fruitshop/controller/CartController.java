package com.fruitshop.controller;

import com.fruitshop.dto.CartItemRequest;
import com.fruitshop.dto.CartResponse;
import com.fruitshop.dto.MessageResponse;
import com.fruitshop.service.CartService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse get() {
        return cartService.getCart();
    }

    @PostMapping
    public CartResponse add(@Valid @RequestBody CartItemRequest req) {
        return cartService.addToCart(req);
    }

    @PutMapping("/{fruitId}")
    public CartResponse update(@PathVariable Long fruitId, @RequestParam BigDecimal quantityKg) {
        return cartService.updateQuantity(fruitId, quantityKg);
    }

    @PutMapping("/{fruitId}/save-for-later")
    public CartResponse saveForLater(@PathVariable Long fruitId, @RequestParam boolean saved) {
        return cartService.setSavedForLater(fruitId, saved);
    }

    @DeleteMapping("/{fruitId}")
    public CartResponse remove(@PathVariable Long fruitId) {
        return cartService.removeItem(fruitId);
    }

    @DeleteMapping
    public ResponseEntity<MessageResponse> clear() {
        cartService.clearCart();
        return ResponseEntity.ok(new MessageResponse("Cart cleared"));
    }
}
