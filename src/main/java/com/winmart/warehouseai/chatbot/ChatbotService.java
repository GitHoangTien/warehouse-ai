package com.winmart.warehouseai.chatbot;

import com.winmart.warehouseai.entity.*;
import com.winmart.warehouseai.repository.*;
import com.winmart.warehouseai.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatbotService {

    private final StoreInventoryRepository storeInventoryRepository;
    private final StoreAlertRepository     storeAlertRepository;
    private final ProductRepository        productRepository;
    private final InventoryService inventoryService;

    public String process(String question, Long storeId) {

        // Chuẩn hóa câu hỏi — lowercase, bỏ dấu câu
        String q = question.toLowerCase().trim();

        // ─── Hỏi tồn kho sản phẩm cụ thể ──────────────────────
        if (contains(q, "còn bao nhiêu", "tồn kho", "còn không", "có không")) {
            return handleCheckStock(q, storeId);
        }

        // ─── Hỏi hàng sắp hết date ─────────────────────────────
        if (contains(q, "hết date", "hết hạn", "sắp hết hạn", "gần hết hạn")) {
            return handleNearExpiry(storeId);
        }

        // ─── Hỏi hàng sắp hết / hết hàng ──────────────────────
        if (contains(q, "sắp hết hàng", "hết hàng", "sắp hết", "cần nhập")) {
            return handleLowStock(storeId);
        }

        // ─── Nhập hàng vào kho ─────────────────────────────────
        if (contains(q, "nhập", "nhập hàng", "nhập kho")) {
            return handleStockIn(q, storeId);
        }

        // ─── Xuất hàng khỏi kho ────────────────────────────────
        if (contains(q, "xuất", "xuất hàng", "xuất kho", "bán")) {
            return handleStockOut(q, storeId);
        }

        // ─── Xem toàn bộ cảnh báo ──────────────────────────────
        if (contains(q, "cảnh báo", "thông báo", "báo cáo")) {
            return handleAlerts(storeId);
        }

        // ─── Không hiểu câu hỏi ────────────────────────────────
        return "Xin lỗi, tôi chưa hiểu câu hỏi này. Bạn có thể hỏi:\n"
                + "• 'Còn bao nhiêu [tên sản phẩm]?'\n"
                + "• 'Hàng nào sắp hết hạn?'\n"
                + "• 'Hàng nào sắp hết hàng?'\n"
                + "• 'Nhập 50 [tên sản phẩm]'\n"
                + "• 'Xuất 10 [tên sản phẩm]'\n"
                + "• 'Xem cảnh báo'";
    }

    // ─── Xử lý tồn kho sản phẩm cụ thể ────────────────────────

    private String handleCheckStock(String q, Long storeId) {

        // Tìm tên sản phẩm trong câu hỏi
        List<StoreInventory> inventories = storeInventoryRepository
                .findByStoreId(storeId);

        StringBuilder result = new StringBuilder();

        for (StoreInventory inv : inventories) {
            String productName = inv.getProduct().getName().toLowerCase();
            // Kiểm tra tên sản phẩm có trong câu hỏi không
            if (q.contains(productName) ||
                    productName.contains(extractProductKeyword(q))) {

                result.append("📦 ").append(inv.getProduct().getName())
                        .append(": còn ").append(inv.getQuantity())
                        .append(" ").append(inv.getProduct().getUnit());

                if (inv.getQuantity() == 0) {
                    result.append(" ⚠️ HẾT HÀNG");
                } else if (inv.getQuantity() <= inv.getMinQuantity()) {
                    result.append(" ⚠️ SẮP HẾT (tối thiểu ")
                            .append(inv.getMinQuantity()).append(")");
                }

                if (inv.getExpiryDate() != null) {
                    result.append("\n   📅 Hạn sử dụng: ")
                            .append(inv.getExpiryDate());
                }
                result.append("\n");
            }
        }

        return result.isEmpty()
                ? "Không tìm thấy sản phẩm phù hợp trong kho."
                : result.toString();
    }

    // ─── Xử lý hàng sắp hết date ───────────────────────────────

    private String handleNearExpiry(Long storeId) {
        LocalDate today     = LocalDate.now();
        LocalDate alertDate = today.plusDays(30);

        List<StoreInventory> list = storeInventoryRepository
                .findNearExpiryByStore(storeId, today, alertDate);

        if (list.isEmpty()) {
            return "✅ Không có sản phẩm nào sắp hết hạn trong 30 ngày tới.";
        }

        StringBuilder sb = new StringBuilder("⚠️ Sản phẩm sắp hết hạn:\n");
        for (StoreInventory inv : list) {
            long daysLeft = inv.getExpiryDate().toEpochDay()
                    - today.toEpochDay();
            sb.append("• ").append(inv.getProduct().getName())
                    .append(" — hết hạn ").append(inv.getExpiryDate())
                    .append(" (còn ").append(daysLeft).append(" ngày)")
                    .append(", tồn: ").append(inv.getQuantity())
                    .append(" ").append(inv.getProduct().getUnit())
                    .append("\n");
        }
        return sb.toString();
    }

    // ─── Xử lý hàng sắp hết ────────────────────────────────────

    private String handleLowStock(Long storeId) {
        List<StoreInventory> list = storeInventoryRepository
                .findLowStockByStore(storeId);

        // Thêm hàng hết hàng
        List<StoreInventory> outOfStock = storeInventoryRepository
                .findByStoreIdAndQuantity(storeId, 0);

        if (list.isEmpty() && outOfStock.isEmpty()) {
            return "✅ Tất cả sản phẩm đều đủ hàng.";
        }

        StringBuilder sb = new StringBuilder();

        if (!outOfStock.isEmpty()) {
            sb.append("🚨 Hết hàng:\n");
            outOfStock.forEach(inv ->
                    sb.append("• ").append(inv.getProduct().getName()).append("\n"));
        }

        if (!list.isEmpty()) {
            sb.append("⚠️ Sắp hết hàng:\n");
            list.forEach(inv ->
                    sb.append("• ").append(inv.getProduct().getName())
                            .append(" còn ").append(inv.getQuantity())
                            .append("/").append(inv.getMinQuantity())
                            .append(" ").append(inv.getProduct().getUnit())
                            .append("\n"));
        }

        return sb.toString();
    }

    // ─── Xử lý nhập hàng ───────────────────────────────────────

    private String handleStockIn(String q, Long storeId) {
        try {
            int quantity = extractNumber(q);
            String productName = extractProductKeyword(q);

            List<StoreInventory> list = storeInventoryRepository
                    .findByStoreId(storeId);

            for (StoreInventory inv : list) {
                if (inv.getProduct().getName().toLowerCase()
                        .contains(productName)) {
                    inventoryService.updateQuantity(
                            storeId,
                            inv.getProduct().getId(),
                            quantity,
                            InventoryLog.LogType.IN,
                            "Nhập hàng qua chatbot",
                            "MANUAL"
                    );
                    return "✅ Đã nhập " + quantity + " "
                            + inv.getProduct().getUnit()
                            + " " + inv.getProduct().getName()
                            + " vào kho.";
                }
            }
            return "Không tìm thấy sản phẩm: " + productName;

        } catch (Exception e) {
            return "Vui lòng nhập đúng định dạng: 'Nhập 50 [tên sản phẩm]'";
        }
    }

    // ─── Xử lý xuất hàng ───────────────────────────────────────

    private String handleStockOut(String q, Long storeId) {
        try {
            int quantity = extractNumber(q);
            String productName = extractProductKeyword(q);

            List<StoreInventory> list = storeInventoryRepository
                    .findByStoreId(storeId);

            for (StoreInventory inv : list) {
                if (inv.getProduct().getName().toLowerCase()
                        .contains(productName)) {

                    if (inv.getQuantity() < quantity) {
                        return "⚠️ Không đủ hàng! Hiện chỉ còn "
                                + inv.getQuantity() + " "
                                + inv.getProduct().getUnit();
                    }

                    inventoryService.updateQuantity(
                            storeId,
                            inv.getProduct().getId(),
                            quantity,
                            InventoryLog.LogType.OUT,
                            "Xuất hàng qua chatbot",
                            "MANUAL"
                    );
                    return "✅ Đã xuất " + quantity + " "
                            + inv.getProduct().getUnit()
                            + " " + inv.getProduct().getName()
                            + " khỏi kho.";
                }
            }
            return "Không tìm thấy sản phẩm: " + productName;

        } catch (Exception e) {
            return "Vui lòng nhập đúng định dạng: 'Xuất 10 [tên sản phẩm]'";
        }
    }

    // ─── Xem toàn bộ cảnh báo ──────────────────────────────────

    private String handleAlerts(Long storeId) {
        List<StoreAlert> alerts = storeAlertRepository
                .findByStoreIdAndIsResolvedFalse(storeId);

        if (alerts.isEmpty()) {
            return "✅ Không có cảnh báo nào.";
        }

        StringBuilder sb = new StringBuilder("📋 Danh sách cảnh báo:\n");
        alerts.forEach(alert -> {
            String icon = switch (alert.getAlertType()) {
                case OUT_OF_STOCK -> "🚨";
                case LOW_STOCK    -> "⚠️";
                case NEAR_EXPIRY  -> "📅";
                case EXPIRED      -> "❌";
            };
            sb.append(icon).append(" ").append(alert.getMessage()).append("\n");
        });
        return sb.toString();
    }

    // ─── Helper ────────────────────────────────────────────────

    private boolean contains(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    private int extractNumber(String text) {
        String[] words = text.split("\\s+");
        for (String word : words) {
            try {
                return Integer.parseInt(word.replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {}
        }
        throw new RuntimeException("Không tìm thấy số lượng");
    }

    private String extractProductKeyword(String text) {
        // Bỏ các keyword lệnh, giữ lại tên sản phẩm
        return text.replaceAll(
                "còn bao nhiêu|tồn kho|còn không|có không|nhập|xuất|bán|hàng|kho|\\d+",
                "").trim();
    }
}