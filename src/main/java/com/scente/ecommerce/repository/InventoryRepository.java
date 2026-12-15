package com.scente.ecommerce.repository;

import com.scente.ecommerce.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductId(Long productId);

    // Find items where quantity is at or below the alert threshold
    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.lowStockAlert")
    List<Inventory> findLowStockItems();
}
