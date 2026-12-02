package com.fruitshop.controller;

import com.fruitshop.dto.FruitRequest;
import com.fruitshop.dto.FruitResponse;
import com.fruitshop.dto.InventoryResponse;
import com.fruitshop.dto.MessageResponse;
import com.fruitshop.dto.ReviewResponse;
import com.fruitshop.dto.StockAdjustRequest;
import com.fruitshop.service.FruitService;
import com.fruitshop.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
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
public class FruitController {

    private final FruitService fruitService;
    private final ReviewService reviewService;

    public FruitController(FruitService fruitService, ReviewService reviewService) {
        this.fruitService = fruitService;
        this.reviewService = reviewService;
    }

    // ===== Public =====

    @GetMapping("/api/fruits")
    public List<FruitResponse> browse(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) Boolean bestSeller) {
        return fruitService.browse(categoryId, search, featured, bestSeller);
    }

    @GetMapping("/api/fruits/{id}")
    public FruitResponse get(@PathVariable Long id) {
        return fruitService.getPublic(id);
    }

    @GetMapping("/api/fruits/{id}/reviews")
    public List<ReviewResponse> reviews(@PathVariable Long id) {
        return reviewService.forFruit(id);
    }

    // ===== Admin =====

    @GetMapping("/api/admin/fruits")
    public List<FruitResponse> listAll() {
        return fruitService.listAll();
    }

    @PostMapping("/api/admin/fruits")
    public ResponseEntity<FruitResponse> create(@Valid @RequestBody FruitRequest req) {
        return ResponseEntity.ok(fruitService.create(req));
    }

    @PutMapping("/api/admin/fruits/{id}")
    public FruitResponse update(@PathVariable Long id, @Valid @RequestBody FruitRequest req) {
        return fruitService.update(id, req);
    }

    @DeleteMapping("/api/admin/fruits/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        fruitService.delete(id);
        return ResponseEntity.ok(new MessageResponse("Fruit deleted"));
    }

    @PostMapping("/api/admin/fruits/{id}/stock")
    public FruitResponse adjustStock(@PathVariable Long id, @Valid @RequestBody StockAdjustRequest req) {
        return fruitService.adjustStock(id, req);
    }

    @GetMapping("/api/admin/fruits/{id}/inventory")
    public List<InventoryResponse> inventory(@PathVariable Long id) {
        return fruitService.inventoryHistory(id);
    }
}
