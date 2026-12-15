package com.scente.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_status_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Maps to: order_id BIGINT NOT NULL + FOREIGN KEY
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Maps to: old_status VARCHAR(50)
    @Column(name = "old_status", length = 50)
    private String oldStatus;

    // Maps to: new_status VARCHAR(50) NOT NULL
    @Column(name = "new_status", length = 50, nullable = false)
    private String newStatus;

    // Maps to: changed_by BIGINT + FOREIGN KEY
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by")
    private User changedBy;

    // Maps to: notes TEXT
    @Column(columnDefinition = "TEXT")
    private String notes;

    // Maps to: changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    @Column(name = "changed_at", nullable = false, updatable = false)
    private LocalDateTime changedAt;

    // Automatically sets the timestamp when saving for the first time
    @PrePersist
    protected void onCreate() {
        if (this.changedAt == null) {
            this.changedAt = LocalDateTime.now();
        }
    }
}
