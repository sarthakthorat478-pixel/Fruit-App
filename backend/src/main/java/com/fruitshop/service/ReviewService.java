package com.fruitshop.service;

import com.fruitshop.dto.ReviewRequest;
import com.fruitshop.dto.ReviewResponse;
import com.fruitshop.exception.ResourceNotFoundException;
import com.fruitshop.model.Fruit;
import com.fruitshop.model.Review;
import com.fruitshop.model.User;
import com.fruitshop.repository.FruitRepository;
import com.fruitshop.repository.ReviewRepository;
import com.fruitshop.security.CurrentUserProvider;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final FruitRepository fruitRepository;
    private final CurrentUserProvider currentUserProvider;

    public ReviewService(ReviewRepository reviewRepository,
                         FruitRepository fruitRepository,
                         CurrentUserProvider currentUserProvider) {
        this.reviewRepository = reviewRepository;
        this.fruitRepository = fruitRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<ReviewResponse> forFruit(Long fruitId) {
        return reviewRepository.findByFruitIdAndApprovedTrueOrderByCreatedAtDesc(fruitId)
                .stream().map(ReviewResponse::from).toList();
    }

    @Transactional
    public ReviewResponse addOrUpdate(Long fruitId, ReviewRequest req) {
        User user = currentUserProvider.getCurrentUser();
        Fruit fruit = fruitRepository.findById(fruitId)
                .orElseThrow(() -> new ResourceNotFoundException("Fruit not found"));

        Review review = reviewRepository.findByUserAndFruitId(user, fruitId).orElseGet(Review::new);
        review.setFruit(fruit);
        review.setUser(user);
        review.setUserName(user.getFullName());
        review.setRating(req.rating());
        review.setComment(req.comment());
        review.setApproved(true);
        reviewRepository.save(review);

        recomputeRating(fruit);
        return ReviewResponse.from(review);
    }

    @Transactional
    public void delete(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        Fruit fruit = review.getFruit();
        reviewRepository.delete(review);
        recomputeRating(fruit);
    }

    private void recomputeRating(Fruit fruit) {
        List<Review> approved = reviewRepository.findByFruitIdAndApprovedTrueOrderByCreatedAtDesc(fruit.getId());
        int count = approved.size();
        double avg = approved.stream().mapToInt(Review::getRating).average().orElse(0);
        fruit.setReviewCount(count);
        fruit.setAvgRating(Math.round(avg * 10.0) / 10.0);
        fruitRepository.save(fruit);
    }
}
