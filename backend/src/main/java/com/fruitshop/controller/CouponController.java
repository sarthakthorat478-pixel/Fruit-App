package com.fruitshop.controller;

import com.fruitshop.dto.CouponRequest;
import com.fruitshop.dto.CouponResponse;
import com.fruitshop.dto.MessageResponse;
import com.fruitshop.exception.BadRequestException;
import com.fruitshop.model.Coupon;
import com.fruitshop.service.CouponService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    /** Validate a coupon against a subtotal and preview the discount (for the checkout screen). */
    @GetMapping("/api/coupons/validate")
    public Map<String, Object> validate(@RequestParam String code, @RequestParam BigDecimal subtotal) {
        try {
            Coupon c = couponService.validate(code, subtotal);
            BigDecimal discount = couponService.computeDiscount(c, subtotal);
            return Map.of("valid", true, "code", c.getCode(), "discount", discount,
                    "message", "Coupon applied! You save " + discount);
        } catch (BadRequestException ex) {
            return Map.of("valid", false, "discount", BigDecimal.ZERO, "message", ex.getMessage());
        }
    }

    @GetMapping("/api/admin/coupons")
    public List<CouponResponse> list() {
        return couponService.listAll();
    }

    @PostMapping("/api/admin/coupons")
    public ResponseEntity<CouponResponse> create(@Valid @RequestBody CouponRequest req) {
        return ResponseEntity.ok(couponService.create(req));
    }

    @PutMapping("/api/admin/coupons/{id}")
    public CouponResponse update(@PathVariable Long id, @Valid @RequestBody CouponRequest req) {
        return couponService.update(id, req);
    }

    @DeleteMapping("/api/admin/coupons/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        couponService.delete(id);
        return ResponseEntity.ok(new MessageResponse("Coupon deleted"));
    }
}
