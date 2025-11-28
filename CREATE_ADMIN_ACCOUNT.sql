-- ============================================
-- CREATE ADMIN ACCOUNT - MVP TOEIC
-- ============================================

-- Xóa tài khoản cũ nếu tồn tại (không bắt buộc)
-- DELETE FROM users WHERE email = 'admin@toeic.com';

-- Insert admin account
-- Password: Admin@123 (đã mã hóa bằng BCrypt)
-- Để mã hóa: $2a$10$slYQmyNdGzin7olVafeeu.32JHPhx8/excut0KUQgO3gSvxkP8eYm
INSERT INTO users (email, password_hash, full_name, role, created_at)
VALUES (
    'admin@toeic.com',
    '$2a$10$slYQmyNdGzin7olVafeeu.32JHPhx8/excut0KUQgO3gSvxkP8eYm',
    'Admin User',
    'ADMIN',
    NOW()
);

-- Hoặc tạo user thường trước, sau đó cập nhật role
-- Nếu bạn muốn tạo tài khoản thường:
INSERT INTO users (email, password_hash, full_name, role, created_at)
VALUES (
    'user@toeic.com',
    '$2a$10$slYQmyNdGzin7olVafeeu.32JHPhx8/excut0KUQgO3gSvxkP8eYm',
    'Normal User',
    'USER',
    NOW()
);

-- Query kiểm tra
SELECT * FROM users;
