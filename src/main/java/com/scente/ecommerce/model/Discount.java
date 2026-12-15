package com.scente.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "discounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Discount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true ,nullable = false, length = 50)
    private String code;    

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type = Type.FIXED;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal value;

    @Builder.Default
    @Column(name = "min_order_amount", precision = 10, scale = 2)
    private BigDecimal minOrderAmount = BigDecimal.ZERO;

    @Column(name = "max_uses",nullable = true)
    private Integer maxUses;

    @Builder.Default
    @Column(name = "current_uses")
    private int currentUses = 0;    

    @Builder.Default
    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "expires_at",nullable = true)
    private LocalDateTime expiresAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }    
        
    public enum Type {
    PERCENTAGE,FIXED,PWD,SENIOR
    }

}
