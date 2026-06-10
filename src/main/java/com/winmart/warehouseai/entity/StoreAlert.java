package com.winmart.warehouseai.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "store_alerts")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StoreAlert {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertType alertType;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Builder.Default
    private Boolean isResolved = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;

    public enum AlertType {
        LOW_STOCK,      // quantity <= minQuantity
        OUT_OF_STOCK,   // quantity = 0
        NEAR_EXPIRY,    // còn <= expiryAlertDays ngày
        EXPIRED         // đã quá hạn
    }
}
