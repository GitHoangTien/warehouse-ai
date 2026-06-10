package com.winmart.warehouseai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Entity
@Table(name = "store_inventory",
        uniqueConstraints = @UniqueConstraint(columnNames = {"store_id", "product_id"}))
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StoreInventory {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer minQuantity = 10;       // ngưỡng cảnh báo riêng từng chi nhánh

    private LocalDate expiryDate;           // hạn sử dụng lô hiện tại

    @Column(nullable = false)
    @Builder.Default
    private Integer expiryAlertDays = 30;   // cảnh báo trước N ngày

    @UpdateTimestamp
    private LocalDateTime lastUpdated;
}
