package com.winmart.warehouseai.repository;

import com.winmart.warehouseai.entity.StoreInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StoreInventoryRepository extends JpaRepository<StoreInventory, Long> {

    // Tìm tồn kho của 1 sản phẩm tại 1 chi nhánh
    Optional<StoreInventory> findByStoreIdAndProductId(Long storeId, Long productId);

    // Lấy toàn bộ tồn kho của 1 chi nhánh
    List<StoreInventory> findByStoreId(Long storeId);

    // AI query: sản phẩm sắp hết hàng tại 1 chi nhánh
    @Query("""
        SELECT i FROM StoreInventory i
        WHERE i.store.id = :storeId
          AND i.quantity <= i.minQuantity
          AND i.quantity > 0
    """)
    List<StoreInventory> findLowStockByStore(@Param("storeId") Long storeId);

    // AI query: sản phẩm hết hàng tại 1 chi nhánh
    List<StoreInventory> findByStoreIdAndQuantity(Long storeId, Integer quantity);

    // AI query: sản phẩm sắp hết date tại 1 chi nhánh
    @Query("""
        SELECT i FROM StoreInventory i
        WHERE i.store.id = :storeId
          AND i.expiryDate IS NOT NULL
          AND i.expiryDate <= :alertDate
          AND i.expiryDate >= :today
        ORDER BY i.expiryDate ASC
    """)
    List<StoreInventory> findNearExpiryByStore(
            @Param("storeId") Long storeId,
            @Param("today") LocalDate today,
            @Param("alertDate") LocalDate alertDate
    );

    // AI query: sản phẩm đã hết hạn
    @Query("""
        SELECT i FROM StoreInventory i
        WHERE i.store.id = :storeId
          AND i.expiryDate IS NOT NULL
          AND i.expiryDate < :today
    """)
    List<StoreInventory> findExpiredByStore(
            @Param("storeId") Long storeId,
            @Param("today") LocalDate today
    );
}