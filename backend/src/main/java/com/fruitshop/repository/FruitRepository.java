package com.fruitshop.repository;

import com.fruitshop.model.Fruit;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FruitRepository extends JpaRepository<Fruit, Long> {

    List<Fruit> findByActiveTrue();

    boolean existsByNameIgnoreCase(String name);

    java.util.Optional<Fruit> findByNameIgnoreCase(String name);

    List<Fruit> findByActiveTrueAndCategoryId(Long categoryId);

    List<Fruit> findByActiveTrueAndNameContainingIgnoreCase(String name);

    List<Fruit> findByActiveTrueAndFeaturedTrue();

    List<Fruit> findByActiveTrueAndBestSellerTrue();

    long countByStockQuantityLessThanEqual(java.math.BigDecimal threshold);

    @Query("SELECT f FROM Fruit f WHERE f.active = true ORDER BY f.soldCount DESC")
    List<Fruit> findTopSelling(org.springframework.data.domain.Pageable pageable);
}
