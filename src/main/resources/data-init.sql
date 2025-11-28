-- =====================================================
-- DATA INITIALIZATION SCRIPT - MVP TOEIC
-- Tự động chạy khi ứng dụng khởi động
-- =====================================================

-- ✅ TẠO TÀI KHOẢN ADMIN NẾU CHƯA TỒN TẠI
INSERT IGNORE INTO users (email, password_hash, full_name, role, created_at)
VALUES (
    'admin@toeic.com',
    '$2a$10$slYQmyNdGzin7olVafeeu.32JHPhx8/excut0KUQgO3gSvxkP8eYm',
    'Admin User',
    'ADMIN',
    NOW()
);

-- ✅ TẠO TÀI KHOẢN USER NẾU CHƯA TỒN TẠI
INSERT IGNORE INTO users (email, password_hash, full_name, role, created_at)
VALUES (
    'user@toeic.com',
    '$2a$10$slYQmyNdGzin7olVafeeu.32JHPhx8/excut0KUQgO3gSvxkP8eYm',
    'Normal User',
    'USER',
    NOW()
);

-- ✅ KIỂM TRA DỮ LIỆU
-- SELECT * FROM users;
