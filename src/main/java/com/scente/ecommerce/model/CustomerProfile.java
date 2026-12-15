package com.scente.ecommerce.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "customer_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FIX 1: Added @OnDelete to match the ON DELETE CASCADE SQL rule
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    private User user;

    // FIX 2: Added nullable = false to match VARCHAR(50) NOT NULL
    @Column(name = "first_name", length = 50, nullable = false)
    private String firstName;

    // FIX 3: Added nullable = false to match VARCHAR(50) NOT NULL
    @Column(name = "last_name", length = 50, nullable = false)
    private String lastName;

    @Column(length = 20)
    private String phone;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Builder.Default
    @Column(name = "is_pwd")
    private boolean isPwd = false;

    @Column(name = "street_address", length = 255)
    private String streetAddress;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String province;

    @Column(columnDefinition = "TEXT") // TEXT handles large Base64 strings
    private String avatarBase64;

    @Column(name = "zip_code", length = 10)
    private String zipCode;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public boolean isSenior() {
    if (this.birthDate == null) return false;
    return Period.between(this.birthDate, LocalDate.now()).getYears() >= 60;
}

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}