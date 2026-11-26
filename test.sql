-- 1. Tạo Database hỗ trợ tiếng Việt UTF-8
CREATE DATABASE IF NOT EXISTS banhang
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE banhang;

-- 2. Tạo bảng users (phục vụ Register, Login, Logout & CRUD User)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    fullname VARCHAR(255) NULL,
    phone VARCHAR(20) NULL,
    avatar VARCHAR(255) NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',   -- Giá trị: 'ADMIN' hoặc 'USER'
    active TINYINT(1) NOT NULL DEFAULT 1,       -- 1: Hoạt động, 0: Khóa
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Tạo bảng category (chuẩn hóa từ thiết kế SQL Server của môn học sang MySQL)
CREATE TABLE IF NOT EXISTS category (
    cate_id INT AUTO_INCREMENT PRIMARY KEY,
    cate_name VARCHAR(255) NOT NULL,
    icons VARCHAR(255) NULL,
    status TINYINT(1) NOT NULL DEFAULT 1        -- 1: Hiển thị, 0: Ẩn
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Thêm dữ liệu mẫu để test Login, Tìm kiếm và Phân trang ngay
-- Lưu ý: Mật khẩu mẫu bên dưới đang ở dạng plain text '123456' để test nhanh.
-- Nếu dùng BCryptPasswordEncoder trong Spring, hãy khởi tạo tài khoản admin qua CommandLineRunner.
INSERT INTO users (username, password, email, fullname, phone, role, active) VALUES
('admin', '123456', 'admin@gmail.com', 'Quản Trị Viên', '0901234567', 'ADMIN', 1),
('user01', '123456', 'user01@gmail.com', 'Nguyễn Văn A', '0912345678', 'USER', 1),
('user02', '123456', 'user02@gmail.com', 'Trần Thị B', '0923456789', 'USER', 1),
('user03', '123456', 'user03@gmail.com', 'Lê Văn C', '0934567890', 'USER', 1),
('user04', '123456', 'user04@gmail.com', 'Phạm Thị D', '0945678901', 'USER', 1),
('user05', '123456', 'user05@gmail.com', 'Hoàng Văn E', '0956789012', 'USER', 1);

INSERT INTO category (cate_name, icons, status) VALUES
('Điện thoại', 'phone.png', 1),
('Laptop', 'laptop.png', 1),
('Máy tính bảng', 'tablet.png', 1),
('Đồng hồ thông minh', 'watch.png', 1),
('Tai nghe & Âm thanh', 'headphone.png', 1),
('Phụ kiện sạc cáp', 'charger.png', 1),
('Bàn phím & Chuột', 'keyboard.png', 1),
('Màn hình máy tính', 'monitor.png', 1),
('Thiết bị mạng', 'router.png', 1),
('Máy ảnh & Quay phim', 'camera.png', 1),
('Đồ gia dụng thông minh', 'smarthome.png', 1),
('Thiết bị lưu trữ', 'storage.png', 1);