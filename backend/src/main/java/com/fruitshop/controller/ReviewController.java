package com.fruitshop.controller;

import com.fruitshop.dto.MessageResponse;
import com.fruitshop.dto.ReviewRequest;
import com.fruitshop.dto.ReviewResponse;
import com.fruitshop.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/api/fruits/{fruitId}/reviews")
    public ResponseEntity<ReviewResponse> add(@PathVariable Long fruitId, @Valid @RequestBody ReviewRequest req) {
        return ResponseEntity.ok(reviewService.addOrUpdate(fruitId, req));
    }

    @DeleteMapping("/api/admin/reviews/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.ok(new MessageResponse("Review deleted"));
    }
}
