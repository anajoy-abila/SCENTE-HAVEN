package com.scente.ecommerce.repository;

import com.scente.ecommerce.model.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {
    // Find a profile using the linked User's ID
    Optional<CustomerProfile> findByUserId(Long userId);


}
