-- =============================================
-- REGION
-- =============================================
CREATE TABLE regions (
                         id          BIGSERIAL       PRIMARY KEY,
                         name        VARCHAR(100)    NOT NULL,
                         code        VARCHAR(10)     NOT NULL UNIQUE,
                         is_active   BOOLEAN         NOT NULL DEFAULT TRUE
);

-- =============================================
-- STORE
-- =============================================
CREATE TABLE stores (
                        id          BIGSERIAL       PRIMARY KEY,
                        name        VARCHAR(100)    NOT NULL,
                        code        VARCHAR(20)     NOT NULL UNIQUE,    -- "WM-HN-001"
                        address     TEXT,
                        phone       VARCHAR(15),
                        region_id   BIGINT          NOT NULL REFERENCES regions(id),
                        manager_id  BIGINT,                             -- FK đến users, thêm sau
                        is_active   BOOLEAN         NOT NULL DEFAULT TRUE,
                        created_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- =============================================
-- USER
-- =============================================
CREATE TABLE users (
                       id              BIGSERIAL       PRIMARY KEY,
                       username        VARCHAR(50)     NOT NULL UNIQUE,
                       password_hash   VARCHAR(255)    NOT NULL,
                       full_name       VARCHAR(100)    NOT NULL,
                       role            VARCHAR(30)     NOT NULL
                           CHECK (role IN ('CHAIN_ADMIN','REGION_MANAGER','STORE_MANAGER','STAFF')),
                       store_id        BIGINT          REFERENCES stores(id),
                       region_id       BIGINT          REFERENCES regions(id),
                       is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
                       created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Thêm FK manager_id sau khi có bảng users
ALTER TABLE stores
    ADD CONSTRAINT fk_store_manager
        FOREIGN KEY (manager_id) REFERENCES users(id);

-- =============================================
-- CATEGORY
-- =============================================
CREATE TABLE categories (
                            id          BIGSERIAL       PRIMARY KEY,
                            name        VARCHAR(100)    NOT NULL,
                            code        VARCHAR(20)     NOT NULL UNIQUE,
                            description TEXT,
                            is_active   BOOLEAN         NOT NULL DEFAULT TRUE,
                            created_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- =============================================
-- PRODUCT
-- =============================================
CREATE TABLE products (
                          id          BIGSERIAL       PRIMARY KEY,
                          name        VARCHAR(200)    NOT NULL,
                          sku         VARCHAR(50)     NOT NULL UNIQUE,
                          barcode     VARCHAR(50)     UNIQUE,
                          unit        VARCHAR(20)     NOT NULL,
                          category_id BIGINT          NOT NULL REFERENCES categories(id),
                          is_active   BOOLEAN         NOT NULL DEFAULT TRUE,
                          created_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- =============================================
-- INDEX
-- =============================================
CREATE INDEX idx_stores_region     ON stores(region_id);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_sku      ON products(sku);
CREATE INDEX idx_products_barcode  ON products(barcode);
CREATE INDEX idx_users_store       ON users(store_id);
CREATE INDEX idx_users_region      ON users(region_id);