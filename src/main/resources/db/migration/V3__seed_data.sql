-- =============================================
-- DỮ LIỆU MẪU ĐỂ TEST
-- =============================================

-- Region
INSERT INTO regions (name, code) VALUES
                                     ('Hà Nội',        'HN'),
                                     ('Hồ Chí Minh',   'HCM'),
                                     ('Đà Nẵng',       'DN');

-- Store
INSERT INTO stores (name, code, address, phone, region_id) VALUES
                                                               ('Winmart+ Cầu Giấy',   'WM-HN-001',  '144 Xuân Thủy, Cầu Giấy, HN',     '0241234001', 1),
                                                               ('Winmart+ Đống Đa',    'WM-HN-002',  '32 Tây Sơn, Đống Đa, HN',          '0241234002', 1),
                                                               ('Winmart+ Quận 1',     'WM-HCM-001', '10 Nguyễn Huệ, Quận 1, HCM',       '0281234001', 2),
                                                               ('Winmart+ Hải Châu',   'WM-DN-001',  '88 Trần Phú, Hải Châu, Đà Nẵng',   '0511234001', 3);

-- User (password_hash = bcrypt của "password123")
INSERT INTO users (username, password_hash, full_name, role, store_id, region_id) VALUES
                                                                                      ('admin',       '$2a$10$xxx', 'Nguyễn Admin',    'CHAIN_ADMIN',    NULL, NULL),
                                                                                      ('manager_hn',  '$2a$10$xxx', 'Trần Quản Lý HN', 'REGION_MANAGER', NULL, 1),
                                                                                      ('manager_wm1', '$2a$10$xxx', 'Lê Văn Manager',  'STORE_MANAGER',  1,    NULL),
                                                                                      ('staff_wm1',   '$2a$10$xxx', 'Phạm Thị Staff',  'STAFF',          1,    NULL);

-- Category
INSERT INTO categories (name, code, description) VALUES
                                                     ('Đồ uống',         'DU',  'Nước ngọt, nước suối, sữa, trà'),
                                                     ('Thực phẩm khô',   'TPK', 'Mì gói, gạo, ngũ cốc'),
                                                     ('Thực phẩm tươi',  'TPT', 'Sữa tươi, bánh mì, đồ ăn nhanh'),
                                                     ('Bánh kẹo',        'BK',  'Bánh quy, kẹo, snack'),
                                                     ('Hóa mỹ phẩm',     'HMP', 'Dầu gội, xà phòng, kem đánh răng');

-- Product
INSERT INTO products (name, sku, barcode, unit, category_id) VALUES
                                                                 ('Sữa tươi TH True Milk 1L',        'SP001', '8936086010001', 'hộp',   3),
                                                                 ('Mì Hảo Hảo tôm chua cay',         'SP002', '8934588010001', 'gói',   2),
                                                                 ('Nước ngọt Coca-Cola 330ml',        'SP003', '5449000054227', 'lon',   1),
                                                                 ('Bánh Oreo socola',                 'SP004', '7622210960528', 'gói',   4),
                                                                 ('Dầu gội Clear Men 180ml',          'SP005', '8934804010001', 'chai',  5),
                                                                 ('Sữa Vinamilk không đường 200ml',   'SP006', '8934673610001', 'hộp',   3),
                                                                 ('Mì 3 Miền bò hầm rau thơm',       'SP007', '8934588020001', 'gói',   2),
                                                                 ('Nước suối Aquafina 500ml',         'SP008', '8934867010001', 'chai',  1);

-- Store Inventory (chi nhánh WM-HN-001)
INSERT INTO store_inventory
(store_id, product_id, quantity, min_quantity, expiry_date, expiry_alert_days)
VALUES
    (1, 1,  5,  10, CURRENT_DATE + 6,   7),   -- sữa TH: còn 5, sắp hết + gần date
    (1, 2,  150, 20, CURRENT_DATE + 180, 30),  -- mì Hảo Hảo: đủ hàng
    (1, 3,  0,  15, CURRENT_DATE + 365, 60),   -- Coca: hết hàng
    (1, 4,  30,  10, CURRENT_DATE + 90,  30),  -- Oreo: bình thường
    (1, 5,  8,  10, CURRENT_DATE + 300, 60),   -- Clear Men: sắp hết hàng
    (1, 6,  12,  10, CURRENT_DATE + 10,  7),   -- Vinamilk: gần hết date
    (1, 7,  200, 20, CURRENT_DATE + 200, 30),  -- Mì 3 miền: đủ
    (1, 8,  45,  15, CURRENT_DATE + 400, 60);  -- Aquafina: đủ