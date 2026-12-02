package com.fruitshop.repository;

import com.fruitshop.model.CartItem;
import com.fruitshop.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUserAndSavedForLaterFalse(User user);

    List<CartItem> findByUserAndSavedForLaterTrue(User user);

    List<CartItem> findByUser(User user);

    Optional<CartItem> findByUserAndFruitId(User user, Long fruitId);

    @Transactional
    void deleteByUserAndSavedForLaterFalse(User user);
}
