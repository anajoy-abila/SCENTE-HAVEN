package com.scente.ecommerce.repository;

import com.scente.ecommerce.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    Page<Order> findByUserIdAndDeletedFalse(Long userId, Pageable pageable);

    Page<Order> findAllByDeletedFalse(Pageable pageable);

    List<Order> findAllByUserIdAndDeletedFalse(Long userId);
}