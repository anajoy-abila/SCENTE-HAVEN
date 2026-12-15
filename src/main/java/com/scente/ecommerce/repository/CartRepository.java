package com.scente.ecommerce.repository;

import com.scente.ecommerce.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    List<Cart> findByUserId(Long userId);

    Optional<Cart> findByUserIdAndProductId(Long userId, Long productId);

    Optional<Cart> findByIdAndUserId(Long id, Long userId);

    void deleteAllByUserId(Long userId);

    int countByUserId(Long userId);
}
