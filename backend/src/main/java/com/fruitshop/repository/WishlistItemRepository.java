package com.fruitshop.repository;

import com.fruitshop.model.User;
import com.fruitshop.model.WishlistItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    List<WishlistItem> findByUserOrderByCreatedAtDesc(User user);

    Optional<WishlistItem> findByUserAndFruitId(User user, Long fruitId);

    boolean existsByUserAndFruitId(User user, Long fruitId);
}
