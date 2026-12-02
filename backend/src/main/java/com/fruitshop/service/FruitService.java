package com.fruitshop.service;

import com.fruitshop.dto.FruitRequest;
import com.fruitshop.dto.FruitResponse;
import com.fruitshop.dto.InventoryResponse;
import com.fruitshop.dto.StockAdjustRequest;
import com.fruitshop.exception.BadRequestException;
import com.fruitshop.exception.ResourceNotFoundException;
import com.fruitshop.model.Category;
import com.fruitshop.model.Fruit;
import com.fruitshop.model.FruitImage;
import com.fruitshop.model.Inventory;
import com.fruitshop.model.InventoryType;
import com.fruitshop.repository.CategoryRepository;
import com.fruitshop.repository.FruitRepository;
import com.fruitshop.repository.InventoryRepository;
import com.fruitshop.security.CurrentUserProvider;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FruitService {

    private final FruitRepository fruitRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;
    private final CurrentUserProvider currentUserProvider;

    public FruitService(FruitRepository fruitRepository,
                        CategoryRepository categoryRepository,
                        InventoryRepository inventoryRepository,
                        CurrentUserProvider currentUserProvider) {
        this.fruitRepository = fruitRepository;
        this.categoryRepository = categoryRepository;
        this.inventoryRepository = inventoryRepository;
        this.currentUserProvider = currentUserProvider;
    }

    // ===== Public browsing =====

    public List<FruitResponse> browse(Long categoryId, String search, Boolean featured, Boolean bestSeller) {
        List<Fruit> fruits;
        if (categoryId != null) {
            fruits = fruitRepository.findByActiveTrueAndCategoryId(categoryId);
        } else if (search != null && !search.isBlank()) {
            fruits = fruitRepository.findByActiveTrueAndNameContainingIgnoreCase(search);
        } else if (Boolean.TRUE.equals(featured)) {
            fruits = fruitRepository.findByActiveTrueAndFeaturedTrue();
        } else if (Boolean.TRUE.equals(bestSeller)) {
            fruits = fruitRepository.findByActiveTrueAndBestSellerTrue();
        } else {
            fruits = fruitRepository.findByActiveTrue();
        }
        return fruits.stream().map(FruitResponse::from).toList();
    }

    public FruitResponse getPublic(Long id) {
        return FruitResponse.from(find(id));
    }

    // ===== Admin =====

    public List<FruitResponse> listAll() {
        return fruitRepository.findAll().stream().map(FruitResponse::from).toList();
    }

    @Transactional
    public FruitResponse create(FruitRequest req) {
        Fruit f = new Fruit();
        apply(f, req);
        f.setStockQuantity(req.stockQuantity());
        f.setAvailableQuantity(req.stockQuantity());
        Fruit saved = fruitRepository.save(f);

        if (req.stockQuantity() != null && req.stockQuantity().signum() > 0) {
            recordInventory(saved, InventoryType.IN, req.stockQuantity(), saved.getStockQuantity(), "Initial stock");
        }
        return FruitResponse.from(saved);
    }

    @Transactional
    public FruitResponse update(Long id, FruitRequest req) {
        Fruit f = find(id);
        BigDecimal oldStock = f.getStockQuantity();
        apply(f, req);
        // Update stock explicitly and log the adjustment difference.
        BigDecimal newStock = req.stockQuantity();
        if (newStock != null && newStock.compareTo(oldStock) != 0) {
            f.setStockQuantity(newStock);
            f.setAvailableQuantity(newStock);
            recordInventory(f, InventoryType.ADJUSTMENT, newStock.subtract(oldStock), newStock, "Edited via product form");
        }
        return FruitResponse.from(fruitRepository.save(f));
    }

    public void delete(Long id) {
        fruitRepository.delete(find(id));
    }

    @Transactional
    public FruitResponse adjustStock(Long id, StockAdjustRequest req) {
        Fruit f = find(id);
        InventoryType type;
        try {
            type = InventoryType.valueOf(req.type().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid inventory type: " + req.type());
        }
        BigDecimal qty = req.quantity().abs();
        BigDecimal newStock = switch (type) {
            case IN -> f.getStockQuantity().add(qty);
            case OUT -> f.getStockQuantity().subtract(qty);
            case ADJUSTMENT -> qty; // ADJUSTMENT sets the absolute on-hand quantity
        };
        if (newStock.signum() < 0) {
            throw new BadRequestException("Resulting stock cannot be negative");
        }
        f.setStockQuantity(newStock);
        f.setAvailableQuantity(newStock);
        fruitRepository.save(f);
        recordInventory(f, type, type == InventoryType.OUT ? qty.negate() : qty, newStock, req.note());
        return FruitResponse.from(f);
    }

    public List<InventoryResponse> inventoryHistory(Long fruitId) {
        find(fruitId);
        return inventoryRepository.findByFruitIdOrderByCreatedAtDesc(fruitId)
                .stream().map(InventoryResponse::from).toList();
    }

    // ===== helpers =====

    private void recordInventory(Fruit fruit, InventoryType type, BigDecimal qty, BigDecimal balanceAfter, String note) {
        String by;
        try {
            by = currentUserProvider.getCurrentUser().getUsername();
        } catch (RuntimeException ex) {
            by = "system";
        }
        inventoryRepository.save(new Inventory(fruit, type, qty, balanceAfter, note, by));
    }

    private Fruit find(Long id) {
        return fruitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fruit not found with id " + id));
    }

    private void apply(Fruit f, FruitRequest req) {
        f.setName(req.name());
        f.setDescription(req.description());
        f.setPricePerKg(req.pricePerKg());
        f.setOriginCountry(req.originCountry());
        f.setNutritionalInfo(req.nutritionalInfo());
        f.setExpiryDate(req.expiryDate());
        if (req.active() != null) f.setActive(req.active());
        if (req.featured() != null) f.setFeatured(req.featured());
        if (req.seasonal() != null) f.setSeasonal(req.seasonal());
        if (req.bestSeller() != null) f.setBestSeller(req.bestSeller());

        if (req.categoryId() != null) {
            Category category = categoryRepository.findById(req.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + req.categoryId()));
            f.setCategory(category);
        } else {
            f.setCategory(null);
        }

        // Replace images.
        f.getImages().clear();
        if (req.imageUrls() != null) {
            boolean first = true;
            for (String url : req.imageUrls()) {
                if (url == null || url.isBlank()) continue;
                f.addImage(new FruitImage(url.trim(), first));
                first = false;
            }
        }
    }
}
