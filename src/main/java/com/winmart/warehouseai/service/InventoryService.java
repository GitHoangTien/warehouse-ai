package com.winmart.warehouseai.service;

import com.winmart.warehouseai.entity.*;
import com.winmart.warehouseai.exception.ResourceNotFoundException;
import com.winmart.warehouseai.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final StoreInventoryRepository storeInventoryRepository;
    private final InventoryLogRepository   inventoryLogRepository;
    private final StoreAlertRepository     storeAlertRepository;
    private final StoreRepository          storeRepository;
    private final ProductRepository        productRepository;

    // ─── Xem tồn kho ───────────────────────────────────────────

    public List<StoreInventory> getByStore(Long storeId) {
        return storeInventoryRepository.findByStoreId(storeId);
    }

    public StoreInventory getByStoreAndProduct(Long storeId, Long productId) {
        return storeInventoryRepository
                .findByStoreIdAndProductId(storeId, productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy tồn kho: store=" + storeId + " product=" + productId));
    }

    // ─── Cập nhật tồn kho (AI gọi vào đây) ────────────────────

    @Transactional
    public StoreInventory updateQuantity(Long storeId, Long productId,
                                         int quantityChange,
                                         InventoryLog.LogType type,
                                         String note, String source) {

        StoreInventory inv = storeInventoryRepository
                .findByStoreIdAndProductId(storeId, productId)
                .orElseGet(() -> createNewInventory(storeId, productId));

        int before = inv.getQuantity();
        int after  = type == InventoryLog.LogType.IN
                ? before + quantityChange
                : Math.max(0, before - quantityChange);

        inv.setQuantity(after);
        storeInventoryRepository.save(inv);

        // Ghi log
        inventoryLogRepository.save(InventoryLog.builder()
                .store(inv.getStore())
                .product(inv.getProduct())
                .type(type)
                .quantityChange(quantityChange)
                .quantityBefore(before)
                .quantityAfter(after)
                .note(note)
                .source(source != null ? source : "AI_AUTO")
                .build());

        // Kiểm tra và tạo cảnh báo
        checkAndCreateAlerts(inv);

        return inv;
    }

    // ─── Kiểm tra cảnh báo ─────────────────────────────────────

    public void checkAndCreateAlerts(StoreInventory inv) {
        Long storeId   = inv.getStore().getId();
        Long productId = inv.getProduct().getId();

        // Hết hàng
        if (inv.getQuantity() == 0) {
            createAlertIfNotExists(inv, StoreAlert.AlertType.OUT_OF_STOCK,
                    "Sản phẩm " + inv.getProduct().getName() + " đã hết hàng");
        }
        // Sắp hết hàng
        else if (inv.getQuantity() <= inv.getMinQuantity()) {
            createAlertIfNotExists(inv, StoreAlert.AlertType.LOW_STOCK,
                    "Sản phẩm " + inv.getProduct().getName()
                            + " còn " + inv.getQuantity()
                            + " " + inv.getProduct().getUnit()
                            + ", dưới ngưỡng tối thiểu " + inv.getMinQuantity());
        }

        // Hết hạn
        if (inv.getExpiryDate() != null) {
            LocalDate today = LocalDate.now();
            if (inv.getExpiryDate().isBefore(today)) {
                createAlertIfNotExists(inv, StoreAlert.AlertType.EXPIRED,
                        "Sản phẩm " + inv.getProduct().getName()
                                + " đã hết hạn ngày " + inv.getExpiryDate());
            }
            // Sắp hết hạn
            else if (!inv.getExpiryDate().isAfter(
                    today.plusDays(inv.getExpiryAlertDays()))) {
                createAlertIfNotExists(inv, StoreAlert.AlertType.NEAR_EXPIRY,
                        "Sản phẩm " + inv.getProduct().getName()
                                + " sẽ hết hạn ngày " + inv.getExpiryDate()
                                + " (còn "
                                + (inv.getExpiryDate().toEpochDay() - today.toEpochDay())
                                + " ngày)");
            }
        }
    }

    // ─── Lấy danh sách cảnh báo ────────────────────────────────

    public List<StoreAlert> getAlerts(Long storeId) {
        return storeAlertRepository.findByStoreIdAndIsResolvedFalse(storeId);
    }

    @Transactional
    public void resolveAlert(Long alertId) {
        storeAlertRepository.findById(alertId).ifPresent(alert -> {
            alert.setIsResolved(true);
            alert.setResolvedAt(LocalDateTime.now());
            storeAlertRepository.save(alert);
        });
    }

    // ─── Helper ────────────────────────────────────────────────

    private StoreInventory createNewInventory(Long storeId, Long productId) {
        Store   store   = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store không tồn tại",storeId));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product không tồn tại", productId));

        return StoreInventory.builder()
                .store(store)
                .product(product)
                .quantity(0)
                .minQuantity(10)
                .expiryAlertDays(30)
                .build();
    }

    private void createAlertIfNotExists(StoreInventory inv,
                                        StoreAlert.AlertType type,
                                        String message) {
        boolean exists = storeAlertRepository
                .existsByStoreIdAndProductIdAndAlertTypeAndIsResolvedFalse(
                        inv.getStore().getId(),
                        inv.getProduct().getId(),
                        type);
        if (!exists) {
            storeAlertRepository.save(StoreAlert.builder()
                    .store(inv.getStore())
                    .product(inv.getProduct())
                    .alertType(type)
                    .message(message)
                    .isResolved(false)
                    .build());
        }
    }
}