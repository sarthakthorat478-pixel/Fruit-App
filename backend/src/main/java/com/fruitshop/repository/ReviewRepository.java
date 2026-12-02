package com.fruitshop.repository;

import com.fruitshop.model.Review;
import com.fruitshop.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByFruitIdAndApprovedTrueOrderByCreatedAtDesc(Long fruitId);

    List<Review> findByFruitIdOrderByCreatedAtDesc(Long fruitId);

    Optional<Review> findByUserAndFruitId(User user, Long fruitId);

    long countByFruitIdAndApprovedTrue(Long fruitId);
}
