package com.winmart.warehouseai.controller;

import com.winmart.warehouseai.entity.InventoryLog;
import com.winmart.warehouseai.entity.StoreAlert;
import com.winmart.warehouseai.entity.StoreInventory;
import com.winmart.warehouseai.service.InventoryService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    // ─── Xem tồn kho ───────────────────────────────────────────

    // GET /api/inventory/store/1
    @GetMapping("/store/{storeId}")
    public ResponseEntity<List<StoreInventory>> getByStore(
            @PathVariable Long storeId) {
        return ResponseEntity.ok(inventoryService.getByStore(storeId));
    }

    // GET /api/inventory/store/1/product/2
    @GetMapping("/store/{storeId}/product/{productId}")
    public ResponseEntity<StoreInventory> getOne(
            @PathVariable Long storeId,
            @PathVariable Long productId) {
        return ResponseEntity.ok(
                inventoryService.getByStoreAndProduct(storeId, productId));
    }

    // ─── Cập nhật tồn kho (AI gọi) ─────────────────────────────

    // POST /api/inventory/update
    // Body: { "storeId":1, "productId":2, "quantity":50,
    //         "type":"IN", "note":"Nhập hàng", "source":"AI_AUTO" }
    @PostMapping("/update")
    public ResponseEntity<StoreInventory> update(
            @RequestBody UpdateRequest req) {
        return ResponseEntity.ok(inventoryService.updateQuantity(
                req.getStoreId(),
                req.getProductId(),
                req.getQuantity(),
                InventoryLog.LogType.valueOf(req.getType()),
                req.getNote(),
                req.getSource()
        ));
    }

    // ─── Cảnh báo ──────────────────────────────────────────────

    // GET /api/inventory/alerts/store/1
    @GetMapping("/alerts/store/{storeId}")
    public ResponseEntity<List<StoreAlert>> getAlerts(
            @PathVariable Long storeId) {
        return ResponseEntity.ok(inventoryService.getAlerts(storeId));
    }

    // PUT /api/inventory/alerts/1/resolve
    @PutMapping("/alerts/{alertId}/resolve")
    public ResponseEntity<Void> resolveAlert(@PathVariable Long alertId) {
        inventoryService.resolveAlert(alertId);
        return ResponseEntity.noContent().build();
    }

    // ─── Request DTO ───────────────────────────────────────────

    @Data
    static class UpdateRequest {
        private Long   storeId;
        private Long   productId;
        private int    quantity;
        private String type;       // "IN" hoặc "OUT"
        private String note;
        private String source;     // "AI_AUTO" hoặc "MANUAL"
    }
}