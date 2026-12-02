package com.fruitshop.service;

import com.fruitshop.dto.CouponRequest;
import com.fruitshop.dto.CouponResponse;
import com.fruitshop.exception.BadRequestException;
import com.fruitshop.exception.ResourceNotFoundException;
import com.fruitshop.model.Coupon;
import com.fruitshop.model.DiscountType;
import com.fruitshop.repository.CouponRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    public List<CouponResponse> listAll() {
        return couponRepository.findAll().stream().map(CouponResponse::from).toList();
    }

    public CouponResponse create(CouponRequest req) {
        if (couponRepository.existsByCodeIgnoreCase(req.code())) {
            throw new BadRequestException("Coupon code '" + req.code() + "' already exists");
        }
        Coupon c = new Coupon();
        apply(c, req);
        return CouponResponse.from(couponRepository.save(c));
    }

    public CouponResponse update(Long id, CouponRequest req) {
        Coupon c = find(id);
        apply(c, req);
        return CouponResponse.from(couponRepository.save(c));
    }

    public void delete(Long id) {
        couponRepository.delete(find(id));
    }

    /** Validate a coupon for a given order subtotal and return the matching entity. */
    public Coupon validate(String code, BigDecimal subtotal) {
        Coupon c = couponRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new BadRequestException("Invalid coupon code"));
        if (!c.isActive()) {
            throw new BadRequestException("This coupon is not active");
        }
        LocalDateTime now = LocalDateTime.now();
        if (c.getValidFrom() != null && now.isBefore(c.getValidFrom())) {
            throw new BadRequestException("This coupon is not valid yet");
        }
        if (c.getValidTo() != null && now.isAfter(c.getValidTo())) {
            throw new BadRequestException("This coupon has expired");
        }
        if (c.getUsageLimit() > 0 && c.getUsedCount() >= c.getUsageLimit()) {
            throw new BadRequestException("This coupon has reached its usage limit");
        }
        if (c.getMinOrderAmount() != null && subtotal.compareTo(c.getMinOrderAmount()) < 0) {
            throw new BadRequestException("Minimum order of " + c.getMinOrderAmount() + " required for this coupon");
        }
        return c;
    }

    public BigDecimal computeDiscount(Coupon c, BigDecimal subtotal) {
        BigDecimal discount;
        if (c.getDiscountType() == DiscountType.PERCENT) {
            discount = subtotal.multiply(c.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (c.getMaxDiscount() != null && c.getMaxDiscount().signum() > 0
                    && discount.compareTo(c.getMaxDiscount()) > 0) {
                discount = c.getMaxDiscount();
            }
        } else {
            discount = c.getDiscountValue();
        }
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    private Coupon find(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id " + id));
    }

    private void apply(Coupon c, CouponRequest req) {
        c.setCode(req.code().toUpperCase());
        c.setDescription(req.description());
        try {
            c.setDiscountType(DiscountType.valueOf(req.discountType().trim().toUpperCase()));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Discount type must be PERCENT or FLAT");
        }
        c.setDiscountValue(req.discountValue());
        c.setMinOrderAmount(req.minOrderAmount() != null ? req.minOrderAmount() : BigDecimal.ZERO);
        c.setMaxDiscount(req.maxDiscount() != null ? req.maxDiscount() : BigDecimal.ZERO);
        c.setValidFrom(req.validFrom());
        c.setValidTo(req.validTo());
        c.setUsageLimit(req.usageLimit() != null ? req.usageLimit() : 0);
        if (req.active() != null) c.setActive(req.active());
        if (req.seasonal() != null) c.setSeasonal(req.seasonal());
    }
}
