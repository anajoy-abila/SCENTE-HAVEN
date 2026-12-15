package com.scente.ecommerce.repository;

import com.scente.ecommerce.model.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {
    // Get the timeline of an order, starting from the most recent change
    List<OrderStatusHistory> findByOrderIdOrderByChangedAtDesc(Long orderId);
}
