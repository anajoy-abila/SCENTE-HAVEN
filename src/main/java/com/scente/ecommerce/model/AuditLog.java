package com.scente.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Maps to: performed_by BIGINT NOT NULL + FOREIGN KEY
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by", nullable = false)
    private User performedBy;

    // Maps to: action VARCHAR(100) NOT NULL
    @Column(nullable = false, length = 100)
    private String action;

    // Maps to: entity_type VARCHAR(50)
    @Column(name = "entity_type", length = 50)
    private String entityType;

    // Maps to: entity_id BIGINT
    @Column(name = "entity_id")
    private Long entityId;

    // Maps to: description TEXT
    @Column(columnDefinition = "TEXT")
    private String description;

    // Maps to: ip_address VARCHAR(45)
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    // Maps to: performed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    @Column(name = "performed_at", nullable = false, updatable = false)
    private LocalDateTime performedAt;

    // Automatically sets the timestamp when the log is first saved
    @PrePersist
    protected void onCreate() {
        if (this.performedAt == null) {
            this.performedAt = LocalDateTime.now();
        }
    }
}
