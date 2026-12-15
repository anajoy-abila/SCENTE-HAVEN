package com.scente.ecommerce.repository;

import com.scente.ecommerce.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // You rarely need custom methods here because calling Order.getItems() 
    // will automatically fetch these, but this is good to have just in case.
    List<OrderItem> findByOrderId(Long orderId);
}
