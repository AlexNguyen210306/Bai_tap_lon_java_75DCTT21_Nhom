-- =========================================================================
-- CƠ SỞ DỮ LIỆU QUẢN LÝ THƯ VIỆN (MySQL / MariaDB - XAMPP)
-- Import trực tiếp trong phpMyAdmin hoặc chạy:
--   mysql -u root < database/quanlythuvien.sql
-- =========================================================================

CREATE DATABASE IF NOT EXISTS quanlythuvien
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE quanlythuvien;

-- -------------------------------------------------------------------------
-- 1. CÁC BẢNG DỮ LIỆU
-- -------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS docgia (
    ma_dg         INT AUTO_INCREMENT PRIMARY KEY,
    ho_ten        VARCHAR(100) NOT NULL,
    ngay_sinh     DATE NULL,
    gioi_tinh     VARCHAR(10) NULL,
    dia_chi       VARCHAR(255) NULL,
    so_dien_thoai VARCHAR(15) NULL UNIQUE,
    email         VARCHAR(100) NULL UNIQUE,
    trang_thai    VARCHAR(50) NOT NULL DEFAULT 'Đang hoạt động'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS taikhoan (
    ma_tk         INT AUTO_INCREMENT PRIMARY KEY,
    ten_dang_nhap VARCHAR(50) NOT NULL UNIQUE,
    salt          VARCHAR(32) NOT NULL,
    mat_khau      CHAR(64) NOT NULL,      -- SHA-256(salt + mật khẩu), dạng hex
    vai_tro       VARCHAR(20) NOT NULL,   -- Quản trị viên | Thủ thư | Độc giả
    trang_thai    TINYINT(1) NOT NULL DEFAULT 1,
    ly_do_khoa    VARCHAR(255) NULL,
    ma_dg         INT NULL UNIQUE,
    CONSTRAINT fk_taikhoan_docgia FOREIGN KEY (ma_dg) REFERENCES docgia(ma_dg)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS theloai (
    ma_tl  INT AUTO_INCREMENT PRIMARY KEY,
    ten_tl VARCHAR(100) NOT NULL UNIQUE,
    mo_ta  VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tacgia (
    ma_tg     INT AUTO_INCREMENT PRIMARY KEY,
    ten_tg    VARCHAR(100) NOT NULL,
    quoc_tich VARCHAR(50) NULL,
    tieu_su   VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS nhaxuatban (
    ma_nxb        INT AUTO_INCREMENT PRIMARY KEY,
    ten_nxb       VARCHAR(150) NOT NULL,
    dia_chi       VARCHAR(255) NULL,
    so_dien_thoai VARCHAR(15) NULL,
    email         VARCHAR(100) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS khosach (
    ma_sach      INT AUTO_INCREMENT PRIMARY KEY,
    ten_sach     VARCHAR(200) NOT NULL,
    ma_tl        INT NOT NULL,
    ma_tg        INT NOT NULL,
    ma_nxb       INT NOT NULL,
    nam_xuat_ban INT NULL,
    so_luong     INT NOT NULL DEFAULT 0,
    trang_thai   VARCHAR(50) NOT NULL DEFAULT 'Đang phục vụ',
    UNIQUE KEY uq_khosach_ten_tg (ten_sach, ma_tg),
    CONSTRAINT fk_khosach_theloai FOREIGN KEY (ma_tl) REFERENCES theloai(ma_tl),
    CONSTRAINT fk_khosach_tacgia FOREIGN KEY (ma_tg) REFERENCES tacgia(ma_tg),
    CONSTRAINT fk_khosach_nxb FOREIGN KEY (ma_nxb) REFERENCES nhaxuatban(ma_nxb)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS datsach (
    ma_dat       INT AUTO_INCREMENT PRIMARY KEY,
    ma_dg        INT NOT NULL,
    sdt          VARCHAR(15) NULL,
    ma_sach      INT NOT NULL,
    ngay_dat     DATE NOT NULL,
    ngay_hen     DATE NOT NULL,
    so_luong     INT NOT NULL DEFAULT 1,
    trang_thai   VARCHAR(50) NOT NULL DEFAULT 'Chờ duyệt',
    ly_do_tu_choi VARCHAR(255) NULL,
    ma_tk        INT NULL,
    CONSTRAINT fk_datsach_docgia FOREIGN KEY (ma_dg) REFERENCES docgia(ma_dg),
    CONSTRAINT fk_datsach_sach FOREIGN KEY (ma_sach) REFERENCES khosach(ma_sach),
    CONSTRAINT fk_datsach_taikhoan FOREIGN KEY (ma_tk) REFERENCES taikhoan(ma_tk)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS phieumuon (
    ma_pm      INT AUTO_INCREMENT PRIMARY KEY,
    ma_dg      INT NOT NULL,
    ma_sach    INT NOT NULL,
    so_luong   INT NOT NULL DEFAULT 1,
    ngay_muon  DATE NOT NULL,
    han_tra    DATE NOT NULL,
    trang_thai VARCHAR(50) NOT NULL DEFAULT 'Đang mượn',
    ma_dat     INT NULL,
    ma_tk      INT NULL,
    CONSTRAINT fk_pm_docgia FOREIGN KEY (ma_dg) REFERENCES docgia(ma_dg),
    CONSTRAINT fk_pm_sach FOREIGN KEY (ma_sach) REFERENCES khosach(ma_sach),
    CONSTRAINT fk_pm_datsach FOREIGN KEY (ma_dat) REFERENCES datsach(ma_dat),
    CONSTRAINT fk_pm_taikhoan FOREIGN KEY (ma_tk) REFERENCES taikhoan(ma_tk)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS phieutra (
    ma_pt        INT AUTO_INCREMENT PRIMARY KEY,
    ma_pm        INT NOT NULL,
    ma_dg        INT NOT NULL,
    ma_sach      INT NOT NULL,
    ngay_muon    DATE NULL,
    han_tra      DATE NULL,
    ngay_tra     DATE NOT NULL,
    so_luong_tra INT NOT NULL DEFAULT 1,
    tinh_trang   VARCHAR(50) NOT NULL DEFAULT 'Tốt',
    tien_phat    DECIMAL(18,2) NOT NULL DEFAULT 0,
    trang_thai   VARCHAR(50) NOT NULL DEFAULT 'Hoàn tất (Đúng hạn)',
    ma_tk        INT NULL,
    CONSTRAINT fk_pt_pm FOREIGN KEY (ma_pm) REFERENCES phieumuon(ma_pm),
    CONSTRAINT fk_pt_docgia FOREIGN KEY (ma_dg) REFERENCES docgia(ma_dg),
    CONSTRAINT fk_pt_sach FOREIGN KEY (ma_sach) REFERENCES khosach(ma_sach),
    CONSTRAINT fk_pt_taikhoan FOREIGN KEY (ma_tk) REFERENCES taikhoan(ma_tk)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS vipham (
    ma_vp           INT AUTO_INCREMENT PRIMARY KEY,
    ma_dg           INT NOT NULL,
    ma_sach         INT NULL,
    loi_vi_pham     VARCHAR(150) NOT NULL,
    hinh_thuc_xu_ly VARCHAR(100) NOT NULL,
    so_tien_phat    DECIMAL(18,2) NOT NULL DEFAULT 0,
    trang_thai      VARCHAR(50) NOT NULL DEFAULT 'Chưa xử lý',
    ma_pm           INT NULL,
    ma_pt           INT NULL,
    ngay_xu_ly      DATETIME NULL,
    ma_tk_xu_ly     INT NULL,
    ghi_chu         VARCHAR(255) NULL,
    CONSTRAINT fk_vp_docgia FOREIGN KEY (ma_dg) REFERENCES docgia(ma_dg),
    CONSTRAINT fk_vp_sach FOREIGN KEY (ma_sach) REFERENCES khosach(ma_sach),
    CONSTRAINT fk_vp_pm FOREIGN KEY (ma_pm) REFERENCES phieumuon(ma_pm),
    CONSTRAINT fk_vp_pt FOREIGN KEY (ma_pt) REFERENCES phieutra(ma_pt),
    CONSTRAINT fk_vp_taikhoan FOREIGN KEY (ma_tk_xu_ly) REFERENCES taikhoan(ma_tk)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS dexuat (
    ma_dx           INT AUTO_INCREMENT PRIMARY KEY,
    ten_sach_dx     VARCHAR(200) NOT NULL,
    nguoi_de_xuat   VARCHAR(100) NULL,
    trang_thai      VARCHAR(50) NOT NULL DEFAULT 'Chờ xử lý',
    ly_do_tu_choi   VARCHAR(255) NULL,
    tac_gia_sach    VARCHAR(150) NULL,
    ly_do_dx        VARCHAR(500) NULL,
    ma_dg           INT NULL,
    ma_sach_kq      INT NULL,
    ma_tk           INT NULL,
    thoi_diem_xu_ly DATETIME NULL,
    ngay_gui        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dx_docgia FOREIGN KEY (ma_dg) REFERENCES docgia(ma_dg),
    CONSTRAINT fk_dx_sach FOREIGN KEY (ma_sach_kq) REFERENCES khosach(ma_sach),
    CONSTRAINT fk_dx_taikhoan FOREIGN KEY (ma_tk) REFERENCES taikhoan(ma_tk)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS giosach (
    ma_gio        INT AUTO_INCREMENT PRIMARY KEY,
    ma_dg         INT NOT NULL,
    ma_sach       INT NOT NULL,
    so_luong      INT NOT NULL DEFAULT 1,
    trang_thai    VARCHAR(50) NOT NULL DEFAULT 'Trong giỏ',
    ly_do_tu_choi VARCHAR(255) NULL,
    ngay_them     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_giosach_dg_sach (ma_dg, ma_sach),
    CONSTRAINT fk_gio_docgia FOREIGN KEY (ma_dg) REFERENCES docgia(ma_dg),
    CONSTRAINT fk_gio_sach FOREIGN KEY (ma_sach) REFERENCES khosach(ma_sach)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS nhatky (
    ma_nk         INT AUTO_INCREMENT PRIMARY KEY,
    ma_tk         INT NULL,
    thoi_gian     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    hanh_dong     VARCHAR(100) NOT NULL,
    bang_tac_dong VARCHAR(50) NOT NULL,
    ma_doi_tuong  INT NULL,
    chi_tiet      VARCHAR(500) NULL,
    dia_chi_ip    VARCHAR(50) NULL,
    CONSTRAINT fk_nhatky_taikhoan FOREIGN KEY (ma_tk) REFERENCES taikhoan(ma_tk)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -------------------------------------------------------------------------
-- 2. CÁC VIEW TÍNH ĐỘNG TỒN KHO & CHI TIẾT
-- -------------------------------------------------------------------------

CREATE OR REPLACE VIEW vw_khosachkhadung AS
SELECT
    s.ma_sach,
    s.ten_sach,
    s.ma_tl,
    s.ma_tg,
    s.ma_nxb,
    s.nam_xuat_ban,
    s.trang_thai,
    s.so_luong AS tong,
    IFNULL(m.sl, 0) AS dang_muon,
    IFNULL(g.sl, 0) AS giu_cho,
    (s.so_luong - IFNULL(m.sl, 0) - IFNULL(g.sl, 0)) AS kha_dung
FROM khosach s
LEFT JOIN (
    SELECT pm.ma_sach, SUM(pm.so_luong - IFNULL(t.sl, 0)) AS sl
    FROM phieumuon pm
    LEFT JOIN (
        SELECT ma_pm, SUM(so_luong_tra) AS sl
        FROM phieutra
        WHERE trang_thai <> 'Đã hủy'
        GROUP BY ma_pm
    ) t ON t.ma_pm = pm.ma_pm
    WHERE pm.trang_thai IN ('Đang mượn', 'Đã trả một phần', 'Quá hạn')
    GROUP BY pm.ma_sach
) m ON m.ma_sach = s.ma_sach
LEFT JOIN (
    SELECT ma_sach, SUM(so_luong) AS sl
    FROM datsach
    WHERE trang_thai = 'Đã duyệt'
    GROUP BY ma_sach
) g ON g.ma_sach = s.ma_sach;

CREATE OR REPLACE VIEW vw_phieumuonmo AS
SELECT
    pm.ma_pm,
    pm.ma_dg,
    dg.ho_ten AS doc_gia,
    dg.so_dien_thoai,
    pm.ma_sach,
    ks.ten_sach,
    pm.so_luong,
    IFNULL(t.sl, 0) AS da_tra,
    (pm.so_luong - IFNULL(t.sl, 0)) AS con_lai,
    pm.ngay_muon,
    pm.han_tra,
    pm.trang_thai,
    CASE WHEN pm.han_tra < CURDATE()
         THEN DATEDIFF(CURDATE(), pm.han_tra) ELSE 0 END AS so_ngay_tre
FROM phieumuon pm
JOIN docgia dg ON dg.ma_dg = pm.ma_dg
JOIN khosach ks ON ks.ma_sach = pm.ma_sach
LEFT JOIN (
    SELECT ma_pm, SUM(so_luong_tra) AS sl
    FROM phieutra
    WHERE trang_thai <> 'Đã hủy'
    GROUP BY ma_pm
) t ON t.ma_pm = pm.ma_pm
WHERE pm.trang_thai IN ('Đang mượn', 'Đã trả một phần', 'Quá hạn')
  AND (pm.so_luong - IFNULL(t.sl, 0)) > 0;

CREATE OR REPLACE VIEW vw_datsachchitiet AS
SELECT
    ds.ma_dat,
    ds.ma_dg,
    dg.ho_ten AS doc_gia,
    IFNULL(ds.sdt, dg.so_dien_thoai) AS sdt,
    ds.ma_sach,
    ks.ten_sach,
    ds.ngay_dat,
    ds.ngay_hen,
    ds.so_luong,
    ds.trang_thai,
    ds.ly_do_tu_choi,
    v.kha_dung,
    CASE WHEN ds.trang_thai IN ('Chờ duyệt', 'Đã duyệt') AND ds.ngay_hen < CURDATE()
         THEN 1 ELSE 0 END AS qua_han_hen
FROM datsach ds
JOIN docgia dg ON dg.ma_dg = ds.ma_dg
JOIN khosach ks ON ks.ma_sach = ds.ma_sach
JOIN vw_khosachkhadung v ON v.ma_sach = ds.ma_sach;

CREATE OR REPLACE VIEW vw_giosachchitiet AS
SELECT
    g.ma_gio,
    g.ma_dg,
    dg.ho_ten AS doc_gia,
    g.ma_sach,
    ks.ten_sach,
    tg.ten_tg AS tac_gia,
    g.so_luong,
    g.trang_thai,
    g.ly_do_tu_choi,
    g.ngay_them,
    v.kha_dung
FROM giosach g
JOIN docgia dg ON dg.ma_dg = g.ma_dg
JOIN khosach ks ON ks.ma_sach = g.ma_sach
JOIN tacgia tg ON tg.ma_tg = ks.ma_tg
JOIN vw_khosachkhadung v ON v.ma_sach = g.ma_sach;

CREATE OR REPLACE VIEW vw_phieutrachitiet AS
SELECT
    pt.ma_pt,
    pt.ma_pm,
    pt.ma_dg,
    dg.ho_ten AS doc_gia,
    pt.ma_sach,
    ks.ten_sach,
    pt.ngay_muon,
    pt.han_tra,
    pt.ngay_tra,
    pt.so_luong_tra,
    pt.tinh_trang,
    pt.tien_phat,
    pt.trang_thai,
    pm.so_luong AS so_luong_muon
FROM phieutra pt
JOIN phieumuon pm ON pm.ma_pm = pt.ma_pm
JOIN docgia dg ON dg.ma_dg = pt.ma_dg
JOIN khosach ks ON ks.ma_sach = pt.ma_sach;

-- -------------------------------------------------------------------------
-- 3. DỮ LIỆU MẪU (chỉ chèn nếu bảng đang trống)
--    Mật khẩu chung: 123456
--    - Quản trị viên: admin / 123456
--    - Thủ thư:       thuthu / 123456
--    - Độc giả:       docgia1 / 123456, docgia2 / 123456
-- -------------------------------------------------------------------------

INSERT IGNORE INTO theloai (ma_tl, ten_tl, mo_ta) VALUES
(1, 'Công nghệ thông tin', 'Sách lập trình, cơ sở dữ liệu, mạng máy tính và AI'),
(2, 'Văn học Việt Nam', 'Tiểu thuyết, truyện ngắn, thơ ca Việt Nam'),
(3, 'Văn học nước ngoài', 'Tác phẩm kinh điển và hiện đại thế giới'),
(4, 'Kinh tế - Quản trị', 'Quản trị kinh doanh, tài chính, marketing'),
(5, 'Kỹ năng sống', 'Phát triển bản thân, giao tiếp, tư duy'),
(6, 'Khoa học tự nhiên', 'Toán học, vật lý, hóa học, sinh học');

INSERT IGNORE INTO tacgia (ma_tg, ten_tg, quoc_tich, tieu_su) VALUES
(1, 'Nguyễn Nhật Ánh', 'Việt Nam', 'Nhà văn nổi tiếng với các tác phẩm tuổi học trò'),
(2, 'Robert C. Martin', 'Mỹ', 'Tác giả Clean Code, chuyên gia kỹ thuật phần mềm'),
(3, 'Paulo Coelho', 'Brazil', 'Tác giả tiểu thuyết Nhà Giả Kim'),
(4, 'Dale Carnegie', 'Mỹ', 'Chuyên gia giao tiếp và phát triển bản thân'),
(5, 'Nam Cao', 'Việt Nam', 'Nhà văn hiện thực xuất sắc của văn học Việt Nam'),
(6, 'Joshua Bloch', 'Mỹ', 'Tác giả Effective Java, kiến trúc sư Java'),
(7, 'Stephen Hawking', 'Anh', 'Nhà vật lý lý thuyết và vũ trụ học nổi tiếng'),
(8, 'Nguyễn Hiến Lê', 'Việt Nam', 'Học giả, dịch giả và tác giả sách kỹ năng');

INSERT IGNORE INTO nhaxuatban (ma_nxb, ten_nxb, dia_chi, so_dien_thoai, email) VALUES
(1, 'NXB Trẻ', '161B Lý Chính Thắng, TP.HCM', '02839316289', 'lienhe@nxbtre.com.vn'),
(2, 'NXB Kim Đồng', '55 Quang Trung, Hà Nội', '02439434730', 'info@nxbkimdong.com.vn'),
(3, 'NXB Lao Động', '175 Giảng Võ, Hà Nội', '02438515380', 'nxblaodong@gmail.com'),
(4, 'NXB Tổng hợp TP.HCM', '62 Nguyễn Thị Minh Khai, TP.HCM', '02838225340', 'tonghop@nxbhcm.com.vn'),
(5, 'O''Reilly Media', 'Sebastopol, California, USA', '001707827700', 'support@oreilly.com');

INSERT IGNORE INTO khosach (ma_sach, ten_sach, ma_tl, ma_tg, ma_nxb, nam_xuat_ban, so_luong, trang_thai) VALUES
(1, 'Clean Code - Mã nguồn sạch', 1, 2, 5, 2008, 8, 'Đang phục vụ'),
(2, 'Effective Java', 1, 6, 5, 2018, 6, 'Đang phục vụ'),
(3, 'Cho tôi xin một vé đi tuổi thơ', 2, 1, 1, 2008, 10, 'Đang phục vụ'),
(4, 'Mắt biếc', 2, 1, 1, 1990, 7, 'Đang phục vụ'),
(5, 'Nhà giả kim', 3, 3, 3, 2013, 12, 'Đang phục vụ'),
(6, 'Đắc nhân tâm', 5, 4, 4, 2016, 15, 'Đang phục vụ'),
(7, 'Chí Phèo', 2, 5, 2, 2015, 9, 'Đang phục vụ'),
(8, 'Lược sử thời gian', 6, 7, 1, 2017, 5, 'Đang phục vụ'),
(9, 'Tôi tự học', 5, 8, 4, 2019, 8, 'Đang phục vụ'),
(10, 'Tôi thấy hoa vàng trên cỏ xanh', 2, 1, 1, 2010, 10, 'Đang phục vụ'),
(11, 'Quẳng gánh lo đi và vui sống', 5, 4, 4, 2018, 6, 'Đang phục vụ'),
(12, 'Sống mòn', 2, 5, 2, 2014, 4, 'Đang phục vụ');

INSERT IGNORE INTO docgia (ma_dg, ho_ten, ngay_sinh, gioi_tinh, dia_chi, so_dien_thoai, email, trang_thai) VALUES
(1, 'Nguyễn Văn An', '2004-05-12', 'Nam', 'Thanh Xuân, Hà Nội', '0912345678', 'an.nguyen@gmail.com', 'Đang hoạt động'),
(2, 'Trần Thị Bình', '2003-11-20', 'Nữ', 'Cầu Giấy, Hà Nội', '0987654321', 'binh.tran@gmail.com', 'Đang hoạt động'),
(3, 'Lê Hoàng Cường', '2005-02-08', 'Nam', 'Đống Đa, Hà Nội', '0905123456', 'cuong.le@gmail.com', 'Đang hoạt động');

-- Tài khoản mặc định (mật khẩu đều là 123456)
INSERT IGNORE INTO taikhoan (ma_tk, ten_dang_nhap, salt, mat_khau, vai_tro, trang_thai, ma_dg) VALUES
(1, 'admin',   'a1b2c3d4e5f6', SHA2(CONCAT('a1b2c3d4e5f6', '123456'), 256), 'Quản trị viên', 1, NULL),
(2, 'thuthu',  'f6e5d4c3b2a1', SHA2(CONCAT('f6e5d4c3b2a1', '123456'), 256), 'Thủ thư',       1, NULL),
(3, 'docgia1', '112233445566', SHA2(CONCAT('112233445566', '123456'), 256), 'Độc giả',       1, 1),
(4, 'docgia2', '665544332211', SHA2(CONCAT('665544332211', '123456'), 256), 'Độc giả',       1, 2);

INSERT IGNORE INTO phieumuon (ma_pm, ma_dg, ma_sach, so_luong, ngay_muon, han_tra, trang_thai, ma_tk) VALUES
(1, 1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 9 DAY), 'Đang mượn', 2),
(2, 2, 5, 1, DATE_SUB(CURDATE(), INTERVAL 18 DAY), DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'Đang mượn', 2);

INSERT IGNORE INTO datsach (ma_dat, ma_dg, sdt, ma_sach, ngay_dat, ngay_hen, so_luong, trang_thai, ma_tk) VALUES
(1, 1, '0912345678', 3, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 2 DAY), 1, 'Chờ duyệt', 3);

INSERT IGNORE INTO dexuat (ma_dx, ten_sach_dx, nguoi_de_xuat, trang_thai, tac_gia_sach, ly_do_dx, ma_dg) VALUES
(1, 'Design Patterns', 'Nguyễn Văn An', 'Chờ xử lý', 'Gang of Four', 'Phục vụ môn Thiết kế phần mềm', 1);

INSERT IGNORE INTO nhatky (ma_nk, ma_tk, hanh_dong, bang_tac_dong, ma_doi_tuong, chi_tiet, dia_chi_ip) VALUES
(1, 1, 'Khởi tạo hệ thống', 'TaiKhoan', 1, 'Tạo dữ liệu mẫu ban đầu cho thư viện', '127.0.0.1');
