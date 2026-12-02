package com.fruitshop.service;

import com.fruitshop.dto.WishlistItemResponse;
import com.fruitshop.exception.ResourceNotFoundException;
import com.fruitshop.model.Fruit;
import com.fruitshop.model.User;
import com.fruitshop.model.WishlistItem;
import com.fruitshop.repository.FruitRepository;
import com.fruitshop.repository.WishlistItemRepository;
import com.fruitshop.security.CurrentUserProvider;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WishlistService {

    private final WishlistItemRepository wishlistRepository;
    private final FruitRepository fruitRepository;
    private final CurrentUserProvider currentUserProvider;

    public WishlistService(WishlistItemRepository wishlistRepository,
                           FruitRepository fruitRepository,
                           CurrentUserProvider currentUserProvider) {
        this.wishlistRepository = wishlistRepository;
        this.fruitRepository = fruitRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<WishlistItemResponse> list() {
        return wishlistRepository.findByUserOrderByCreatedAtDesc(currentUserProvider.getCurrentUser())
                .stream().map(WishlistItemResponse::from).toList();
    }

    @Transactional
    public List<WishlistItemResponse> add(Long fruitId) {
        User user = currentUserProvider.getCurrentUser();
        if (!wishlistRepository.existsByUserAndFruitId(user, fruitId)) {
            Fruit fruit = fruitRepository.findById(fruitId)
                    .orElseThrow(() -> new ResourceNotFoundException("Fruit not found"));
            wishlistRepository.save(new WishlistItem(user, fruit));
        }
        return list();
    }

    @Transactional
    public List<WishlistItemResponse> remove(Long fruitId) {
        User user = currentUserProvider.getCurrentUser();
        wishlistRepository.findByUserAndFruitId(user, fruitId).ifPresent(wishlistRepository::delete);
        return list();
    }
}
