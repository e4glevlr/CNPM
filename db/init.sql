-- =====================================================================
--  Liquid Nutrition - Schema CSDL hợp nhất (MySQL 8.x)
--  Hệ thống quản lý trung tâm dinh dưỡng - Nhập môn CNPM
--  Tổng hợp từ thiết kế của: Đức Anh, Bách, Toản, Gia Bảo, Phan Anh
--  LƯU Ý: file lưu UTF-8; khi nạp bằng dòng lệnh thêm --default-character-set=utf8mb4
-- =====================================================================
-- Bao dam ket noi client dung utf8mb4 du nap bang cong cu nao (Workbench, mysql
-- client, source...) -> tieng Viet khong bi loi khi khong truyen --default-character-set.
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS liquid_nutrition
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE liquid_nutrition;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS tblBill;
DROP TABLE IF EXISTS tblMenuItem;
DROP TABLE IF EXISTS tblAssignedMenu;
DROP TABLE IF EXISTS tblBookedPackage;
DROP TABLE IF EXISTS tblBooking;
DROP TABLE IF EXISTS tblFood;
DROP TABLE IF EXISTS tblPackage;
DROP TABLE IF EXISTS tblClient;
DROP TABLE IF EXISTS tblUser;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------- Nhóm Danh mục / Nhân sự ----------
CREATE TABLE tblUser (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    fullName    VARCHAR(100) NOT NULL,
    role        VARCHAR(20)  NOT NULL,            -- Manager / Consultant / Nutritionist
    phoneNumber VARCHAR(20),
    email       VARCHAR(100),
    note        TEXT
);

CREATE TABLE tblClient (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    fullName    VARCHAR(100) NOT NULL,
    phoneNumber VARCHAR(20),
    email       VARCHAR(100),
    address     VARCHAR(200),
    weight      FLOAT,
    height      FLOAT,
    healthNote  TEXT
);

CREATE TABLE tblFood (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    foodCode    VARCHAR(20)  NOT NULL UNIQUE,
    category    VARCHAR(50),
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    calories    FLOAT NOT NULL DEFAULT 0,
    protein     FLOAT DEFAULT 0,
    carbs       FLOAT DEFAULT 0,
    fat         FLOAT DEFAULT 0,
    fiber       FLOAT DEFAULT 0
);

CREATE TABLE tblPackage (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    packageCode VARCHAR(20)  NOT NULL UNIQUE,
    name        VARCHAR(100) NOT NULL,
    maxDuration INT DEFAULT 0,                    -- thời lượng tối đa (ngày)
    description VARCHAR(500),
    price       DECIMAL(18,2) NOT NULL DEFAULT 0
);

-- ---------- Nhóm Giao dịch ----------
CREATE TABLE tblBooking (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    client_id  INT NOT NULL,
    user_id    INT NOT NULL,                      -- chuyên gia/nhân viên phụ trách
    bookDate   DATE NOT NULL,
    bookTime   TIME NOT NULL,
    healthGoal VARCHAR(500),
    status     VARCHAR(20) NOT NULL DEFAULT 'Chờ tư vấn',
    totalAmount DECIMAL(18,2) NOT NULL DEFAULT 0, -- tạm tính = tổng giá các gói
    CONSTRAINT fk_booking_client FOREIGN KEY (client_id) REFERENCES tblClient(id),
    CONSTRAINT fk_booking_user   FOREIGN KEY (user_id)   REFERENCES tblUser(id)
);

-- Quan hệ n-n giữa Booking và Package (liệu trình gộp nhiều gói)
CREATE TABLE tblBookedPackage (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    package_id INT NOT NULL,
    quantity   INT NOT NULL DEFAULT 1,
    price      DECIMAL(18,2) NOT NULL DEFAULT 0,  -- đơn giá chốt tại thời điểm đặt
    CONSTRAINT fk_bp_booking FOREIGN KEY (booking_id) REFERENCES tblBooking(id) ON DELETE CASCADE,
    CONSTRAINT fk_bp_package FOREIGN KEY (package_id) REFERENCES tblPackage(id)
);

-- ---------- Nhóm Thực đơn / Giáo án dinh dưỡng ----------
CREATE TABLE tblAssignedMenu (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    booking_id    INT NOT NULL,
    user_id       INT NOT NULL,                   -- chuyên gia thiết lập
    assignedDate  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    totalCalories FLOAT DEFAULT 0,
    CONSTRAINT fk_menu_booking FOREIGN KEY (booking_id) REFERENCES tblBooking(id),
    CONSTRAINT fk_menu_user    FOREIGN KEY (user_id)    REFERENCES tblUser(id)
);

CREATE TABLE tblMenuItem (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    menu_id         INT NOT NULL,
    food_id         INT NOT NULL,
    quantity        FLOAT NOT NULL DEFAULT 1,     -- số khẩu phần
    currentCalories FLOAT DEFAULT 0,              -- calo thực tế = quantity * food.calories
    CONSTRAINT fk_item_menu FOREIGN KEY (menu_id) REFERENCES tblAssignedMenu(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_food FOREIGN KEY (food_id) REFERENCES tblFood(id)
);

-- ---------- Hóa đơn (1-1 với Booking) ----------
CREATE TABLE tblBill (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    booking_id    INT NOT NULL UNIQUE,            -- mỗi lượt dịch vụ chỉ 1 hóa đơn
    user_id       INT NOT NULL,                   -- nhân viên lập hóa đơn
    exportDate    DATE NOT NULL,
    totalAmount   DECIMAL(18,2) NOT NULL DEFAULT 0,
    paymentMethod VARCHAR(30) DEFAULT 'Tiền mặt',
    CONSTRAINT fk_bill_booking FOREIGN KEY (booking_id) REFERENCES tblBooking(id),
    CONSTRAINT fk_bill_user    FOREIGN KEY (user_id)    REFERENCES tblUser(id)
);

-- =====================================================================
--  DỮ LIỆU MẪU
-- =====================================================================
-- Tài khoản (mật khẩu đều là 123456)
INSERT INTO tblUser (username, password, fullName, role, phoneNumber, email, note) VALUES
('manager01',   '123456', 'Quản Lý A',          'Manager',      '0911111111', 'manager@liquid.vn',  'Quản lý trung tâm'),
('tuvan01',     '123456', 'Nguyễn Văn B',       'Consultant',   '0922222222', 'tuvan1@liquid.vn',   'Ca sáng'),
('tuvan02',     '123456', 'Trần Thị C',         'Consultant',   '0933333333', 'tuvan2@liquid.vn',   'Ca chiều'),
('chuyengia01', '123456', 'BS. Lê Văn D',       'Nutritionist', '0944444444', 'cg1@liquid.vn',      'Chuyên gia giảm cân'),
('chuyengia02', '123456', 'BS. Phạm Thị E',     'Nutritionist', '0955555555', 'cg2@liquid.vn',      'Chuyên gia bệnh lý');

INSERT INTO tblClient (fullName, phoneNumber, email, address, weight, height, healthNote) VALUES
('Nguyễn Văn Khách', '0987654321', 'khach1@mail.com', 'Hà Nội',     75.0, 175.0, 'Béo phì, cần giảm cân'),
('Trần Thị Liên',    '0909090909', 'lien@mail.com',   'Hà Nội',     50.0, 160.0, 'Bình thường'),
('Lê Hoàng Nam',     '0912345678', 'nam@mail.com',    'Bắc Ninh',   68.0, 172.0, 'Muốn tăng cơ'),
('Phạm Minh Tuấn',   '0978123456', 'tuan@mail.com',   'Hải Phòng',  82.0, 178.0, 'Tiểu đường type 2');

INSERT INTO tblFood (foodCode, category, name, description, calories, protein, carbs, fat, fiber) VALUES
('TP01', 'Thịt',     'Ức gà luộc',       'Ức gà luộc không da',          165, 31, 0,  3.6, 0),
('TP02', 'Thịt',     'Đùi gà nướng',     'Đùi gà nướng tách mỡ',         210, 26, 0,  12,  0),
('TP03', 'Tinh bột', 'Cơm gạo lứt',      'Cơm gạo lứt nấu chín',         111, 2.6, 23, 0.9, 1.8),
('TP04', 'Rau củ',   'Bông cải xanh',    'Bông cải xanh hấp',            34,  2.8, 7,  0.4, 2.6),
('TP05', 'Cá',       'Cá hồi áp chảo',   'Phi lê cá hồi',                208, 20, 0,  13,  0),
('TP06', 'Trái cây', 'Chuối',            'Chuối tiêu chín',              89,  1.1, 23, 0.3, 2.6),
('TP07', 'Trứng',    'Trứng gà luộc',    'Trứng gà luộc nguyên quả',     155, 13, 1.1, 11, 0),
('TP08', 'Hạt',      'Yến mạch',         'Yến mạch cán nguyên chất',     389, 17, 66, 7,  10);

INSERT INTO tblPackage (packageCode, name, maxDuration, description, price) VALUES
('GC01', 'Gói giảm cân cơ bản',      30, 'Tư vấn giảm cân trong 30 ngày',            2000000),
('GC02', 'Gói giảm cân cấp tốc',     45, 'Liệu trình giảm cân chuyên sâu',           3500000),
('TC01', 'Gói tăng cơ',              60, 'Tư vấn tăng cơ và dinh dưỡng thể hình',    4000000),
('BL01', 'Gói dinh dưỡng bệnh lý',   90, 'Dinh dưỡng cho người tiểu đường/tim mạch', 5000000);

-- Booking mẫu (user_id là chuyên gia: id 4,5; khách id 1..4)
INSERT INTO tblBooking (client_id, user_id, bookDate, bookTime, healthGoal, status, totalAmount) VALUES
(1, 4, '2026-04-05', '09:00:00', 'Giảm 5kg trong 1 tháng',  'Đã thanh toán', 2000000),
(2, 5, '2026-04-05', '10:00:00', 'Duy trì cân nặng',        'Đã thanh toán', 3500000),
(3, 4, '2026-04-12', '14:00:00', 'Tăng 3kg cơ nạc',         'Đã thanh toán', 4000000),
(4, 5, '2026-04-20', '09:00:00', 'Ổn định đường huyết',     'Đã thanh toán', 5000000),
(1, 4, '2026-05-10', '09:00:00', 'Tái khám giảm cân',       'Chờ tư vấn',    2000000),
(3, 5, '2026-05-10', '15:00:00', 'Tăng cơ giai đoạn 2',     'Chờ tư vấn',    4000000);

INSERT INTO tblBookedPackage (booking_id, package_id, quantity, price) VALUES
(1, 1, 1, 2000000),
(2, 2, 1, 3500000),
(3, 3, 1, 4000000),
(4, 4, 1, 5000000),
(5, 1, 1, 2000000),
(6, 3, 1, 4000000);

-- Hóa đơn cho các booking đã thanh toán (id 1..4)
INSERT INTO tblBill (booking_id, user_id, exportDate, totalAmount, paymentMethod) VALUES
(1, 2, '2026-04-05', 2000000, 'Tiền mặt'),
(2, 2, '2026-04-05', 3500000, 'Chuyển khoản'),
(3, 3, '2026-04-12', 4000000, 'Tiền mặt'),
(4, 2, '2026-04-20', 5000000, 'Chuyển khoản');

-- Một thực đơn mẫu cho booking 1
INSERT INTO tblAssignedMenu (booking_id, user_id, assignedDate, totalCalories) VALUES
(1, 4, '2026-04-05 09:30:00', 330);
INSERT INTO tblMenuItem (menu_id, food_id, quantity, currentCalories) VALUES
(1, 1, 1, 165),
(1, 4, 1, 34),
(1, 3, 1, 111);
