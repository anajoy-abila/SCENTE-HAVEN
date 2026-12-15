package com.scente.ecommerce.repository;

import com.scente.ecommerce.model.ShippingZone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ShippingZoneRepository extends JpaRepository<ShippingZone, Long> {
    // Look up the shipping cost based on the user's province
    Optional<ShippingZone> findByProvince(String province);
}
