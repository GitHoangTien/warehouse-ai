package com.winmart.warehouseai.repository;

import com.winmart.warehouseai.entity.StoreAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoreAlertRepository extends JpaRepository<StoreAlert, Long> {

    // Cảnh báo chưa xử lý của 1 chi nhánh
    List<StoreAlert> findByStoreIdAndIsResolvedFalse(Long storeId);

    // Cảnh báo theo loại tại 1 chi nhánh
    List<StoreAlert> findByStoreIdAndAlertTypeAndIsResolvedFalse(
            Long storeId,
            StoreAlert.AlertType alertType
    );

    // Kiểm tra đã có cảnh báo chưa xử lý chưa (tránh tạo trùng)
    boolean existsByStoreIdAndProductIdAndAlertTypeAndIsResolvedFalse(
            Long storeId,
            Long productId,
            StoreAlert.AlertType alertType
    );
}