package com.winmart.warehouseai.repository;

import com.winmart.warehouseai.entity.InventoryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryLogRepository extends JpaRepository<InventoryLog, Long> {

    // Lịch sử cập nhật của 1 sản phẩm tại 1 chi nhánh
    List<InventoryLog> findByStoreIdAndProductIdOrderByCreatedAtDesc(
            Long storeId, Long productId
    );

    // Toàn bộ log của 1 chi nhánh
    List<InventoryLog> findByStoreIdOrderByCreatedAtDesc(Long storeId);
}