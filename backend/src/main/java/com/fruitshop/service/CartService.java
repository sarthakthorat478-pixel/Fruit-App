package com.fruitshop.service;

import com.fruitshop.dto.CartItemRequest;
import com.fruitshop.dto.CartItemResponse;
import com.fruitshop.dto.CartResponse;
import com.fruitshop.exception.BadRequestException;
import com.fruitshop.exception.ResourceNotFoundException;
import com.fruitshop.model.CartItem;
import com.fruitshop.model.Fruit;
import com.fruitshop.model.User;
import com.fruitshop.repository.CartItemRepository;
import com.fruitshop.repository.FruitRepository;
import com.fruitshop.security.CurrentUserProvider;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final FruitRepository fruitRepository;
    private final CurrentUserProvider currentUserProvider;

    public CartService(CartItemRepository cartItemRepository,
                       FruitRepository fruitRepository,
                       CurrentUserProvider currentUserProvider) {
        this.cartItemRepository = cartItemRepository;
        this.fruitRepository = fruitRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart() {
        return buildResponse(currentUserProvider.getCurrentUser());
    }

    @Transactional
    public CartResponse addToCart(CartItemRequest req) {
        User user = currentUserProvider.getCurrentUser();
        Fruit fruit = fruitRepository.findById(req.fruitId())
                .orElseThrow(() -> new ResourceNotFoundException("Fruit not found"));

        CartItem item = cartItemRepository.findByUserAndFruitId(user, fruit.getId())
                .orElseGet(() -> new CartItem(user, fruit, BigDecimal.ZERO));
        BigDecimal newQty = item.getQuantityKg().add(req.quantityKg());
        ensureStock(fruit, newQty);
        item.setQuantityKg(newQty);
        item.setSavedForLater(false);
        cartItemRepository.save(item);
        return buildResponse(user);
    }

    @Transactional
    public CartResponse updateQuantity(Long fruitId, BigDecimal quantityKg) {
        User user = currentUserProvider.getCurrentUser();
        CartItem item = cartItemRepository.findByUserAndFruitId(user, fruitId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not in cart"));
        if (quantityKg.signum() <= 0) {
            cartItemRepository.delete(item);
            return buildResponse(user);
        }
        ensureStock(item.getFruit(), quantityKg);
        item.setQuantityKg(quantityKg);
        cartItemRepository.save(item);
        return buildResponse(user);
    }

    @Transactional
    public CartResponse setSavedForLater(Long fruitId, boolean saved) {
        User user = currentUserProvider.getCurrentUser();
        CartItem item = cartItemRepository.findByUserAndFruitId(user, fruitId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not in cart"));
        item.setSavedForLater(saved);
        cartItemRepository.save(item);
        return buildResponse(user);
    }

    @Transactional
    public CartResponse removeItem(Long fruitId) {
        User user = currentUserProvider.getCurrentUser();
        cartItemRepository.findByUserAndFruitId(user, fruitId).ifPresent(cartItemRepository::delete);
        return buildResponse(user);
    }

    @Transactional
    public void clearCart() {
        cartItemRepository.deleteByUserAndSavedForLaterFalse(currentUserProvider.getCurrentUser());
    }

    private void ensureStock(Fruit fruit, BigDecimal qty) {
        if (qty.compareTo(fruit.getStockQuantity()) > 0) {
            throw new BadRequestException("Only " + fruit.getStockQuantity() + " kg of " + fruit.getName() + " in stock");
        }
    }

    private CartResponse buildResponse(User user) {
        List<CartItemResponse> active = cartItemRepository.findByUserAndSavedForLaterFalse(user)
                .stream().map(CartItemResponse::from).toList();
        List<CartItemResponse> saved = cartItemRepository.findByUserAndSavedForLaterTrue(user)
                .stream().map(CartItemResponse::from).toList();
        BigDecimal subtotal = active.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(active, saved, subtotal, active.size());
    }
}
