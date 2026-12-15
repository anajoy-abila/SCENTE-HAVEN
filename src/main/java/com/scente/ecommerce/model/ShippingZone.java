package com.scente.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "shipping_zones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingZone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Maps to: province VARCHAR(100) NOT NULL UNIQUE
    @Column(nullable = false, unique = true, length = 100)
    private String province;

    // Maps to: base_rate DECIMAL(10,2) NOT NULL
    @Column(name = "base_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal baseRate;

    // Maps to: per_km_rate DECIMAL(10,2) DEFAULT 0
    @Builder.Default
    @Column(name = "per_km_rate", precision = 10, scale = 2)
    private BigDecimal perKmRate = BigDecimal.ZERO;

    // Maps to: estimated_days INT DEFAULT 3
    @Builder.Default
    @Column(name = "estimated_days")
    private int estimatedDays = 3;
}
