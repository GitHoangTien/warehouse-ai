-- =============================================
-- STORE INVENTORY — tồn kho từng chi nhánh
-- =============================================
CREATE TABLE store_inventory (
                                 id                  BIGSERIAL   PRIMARY KEY,
                                 store_id            BIGINT      NOT NULL REFERENCES stores(id),
                                 product_id          BIGINT      NOT NULL REFERENCES products(id),
                                 quantity            INT         NOT NULL DEFAULT 0 CHECK (quantity >= 0),
                                 min_quantity        INT         NOT NULL DEFAULT 10 CHECK (min_quantity >= 0),
                                 expiry_date         DATE,
                                 expiry_alert_days   INT         NOT NULL DEFAULT 30 CHECK (expiry_alert_days > 0),
                                 last_updated        TIMESTAMP   NOT NULL DEFAULT NOW(),

    -- Mỗi cặp (store, product) chỉ có 1 bản ghi
                                 CONSTRAINT uq_store_product UNIQUE (store_id, product_id)
);

-- =============================================
-- INVENTORY LOG — lịch sử AI cập nhật
-- =============================================
CREATE TABLE inventory_logs (
                                id                  BIGSERIAL   PRIMARY KEY,
                                store_id            BIGINT      NOT NULL REFERENCES stores(id),
                                product_id          BIGINT      NOT NULL REFERENCES products(id),
                                type                VARCHAR(10) NOT NULL CHECK (type IN ('IN', 'OUT')),
                                quantity_change     INT         NOT NULL CHECK (quantity_change > 0),
                                quantity_before     INT         NOT NULL CHECK (quantity_before >= 0),
                                quantity_after      INT         NOT NULL CHECK (quantity_after >= 0),
                                note                TEXT,
                                source              VARCHAR(20) NOT NULL DEFAULT 'AI_AUTO'
                                    CHECK (source IN ('AI_AUTO', 'MANUAL')),
                                created_at          TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- =============================================
-- STORE ALERT — cảnh báo từng chi nhánh
-- =============================================
CREATE TABLE store_alerts (
                              id          BIGSERIAL       PRIMARY KEY,
                              store_id    BIGINT          NOT NULL REFERENCES stores(id),
                              product_id  BIGINT          NOT NULL REFERENCES products(id),
                              alert_type  VARCHAR(20)     NOT NULL
                                  CHECK (alert_type IN ('LOW_STOCK','OUT_OF_STOCK','NEAR_EXPIRY','EXPIRED')),
                              message     TEXT,
                              is_resolved BOOLEAN         NOT NULL DEFAULT FALSE,
                              created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
                              resolved_at TIMESTAMP
);

-- =============================================
-- INDEX — tối ưu query AI hay dùng
-- =============================================

-- Tìm tồn kho theo chi nhánh
CREATE INDEX idx_inv_store         ON store_inventory(store_id);
CREATE INDEX idx_inv_product       ON store_inventory(product_id);

-- AI query hàng sắp hết date hàng ngày
CREATE INDEX idx_inv_expiry        ON store_inventory(expiry_date)
    WHERE expiry_date IS NOT NULL;

-- AI query tồn thấp
CREATE INDEX idx_inv_quantity      ON store_inventory(store_id, quantity);

-- Tra log theo chi nhánh + sản phẩm
CREATE INDEX idx_log_store_product ON inventory_logs(store_id, product_id);
CREATE INDEX idx_log_created       ON inventory_logs(created_at DESC);

-- Tra cảnh báo chưa xử lý
CREATE INDEX idx_alert_unresolved  ON store_alerts(store_id, is_resolved)
    WHERE is_resolved = FALSE;

CREATE INDEX idx_alert_product     ON store_alerts(product_id);