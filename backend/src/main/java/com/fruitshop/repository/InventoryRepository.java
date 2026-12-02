package com.fruitshop.repository;

import com.fruitshop.model.Inventory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByFruitIdOrderByCreatedAtDesc(Long fruitId);
}
