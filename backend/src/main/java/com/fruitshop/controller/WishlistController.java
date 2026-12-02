package com.fruitshop.controller;

import com.fruitshop.dto.WishlistItemResponse;
import com.fruitshop.service.WishlistService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public List<WishlistItemResponse> list() {
        return wishlistService.list();
    }

    @PostMapping("/{fruitId}")
    public List<WishlistItemResponse> add(@PathVariable Long fruitId) {
        return wishlistService.add(fruitId);
    }

    @DeleteMapping("/{fruitId}")
    public List<WishlistItemResponse> remove(@PathVariable Long fruitId) {
        return wishlistService.remove(fruitId);
    }
}
