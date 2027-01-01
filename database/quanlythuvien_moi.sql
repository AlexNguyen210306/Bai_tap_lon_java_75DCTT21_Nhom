-- DATABASE QUẢN LÝ THƯ VIỆN: 17 BẢNG
CREATE DATABASE IF NOT EXISTS quanlythuvien_moi
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE quanlythuvien_moi;

-- NGÂN: DANH MỤC SÁCH
CREATE TABLE IF NOT EXISTS the_loai (
  ma_the_loai INT AUTO_INCREMENT PRIMARY KEY,
  ten_the_loai VARCHAR(100) NOT NULL UNIQUE,
  mo_ta VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS tac_gia (
  ma_tac_gia INT AUTO_INCREMENT PRIMARY KEY,
  ten_tac_gia VARCHAR(100) NOT NULL,
  quoc_tich VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS nha_xuat_ban (
  ma_nha_xuat_ban INT AUTO_INCREMENT PRIMARY KEY,
  ten_nha_xuat_ban VARCHAR(150) NOT NULL UNIQUE,
  dia_chi VARCHAR(255),
  so_dien_thoai VARCHAR(15)
);

-- HÀO: KHO SÁCH
CREATE TABLE IF NOT EXISTS ke_sach (
  ma_ke INT AUTO_INCREMENT PRIMARY KEY,
  ten_ke VARCHAR(100) NOT NULL UNIQUE,
  vi_tri VARCHAR(255),
  suc_chua INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS nha_cung_cap (
  ma_nha_cung_cap INT AUTO_INCREMENT PRIMARY KEY,
  ten_nha_cung_cap VARCHAR(150) NOT NULL UNIQUE,
  dia_chi VARCHAR(255),
  so_dien_thoai VARCHAR(15)
);

CREATE TABLE IF NOT EXISTS sach (
  ma_sach INT AUTO_INCREMENT PRIMARY KEY,
  ten_sach VARCHAR(255) NOT NULL,
  so_luong INT NOT NULL DEFAULT 0 CHECK (so_luong >= 0),
  ma_the_loai INT NOT NULL,
  ma_tac_gia INT NOT NULL,
  ma_nha_xuat_ban INT NOT NULL,
  ma_ke INT,
  ma_nha_cung_cap INT,
  FOREIGN KEY (ma_the_loai) REFERENCES the_loai(ma_the_loai),
  FOREIGN KEY (ma_tac_gia) REFERENCES tac_gia(ma_tac_gia),
  FOREIGN KEY (ma_nha_xuat_ban) REFERENCES nha_xuat_ban(ma_nha_xuat_ban),
  FOREIGN KEY (ma_ke) REFERENCES ke_sach(ma_ke),
  FOREIGN KEY (ma_nha_cung_cap) REFERENCES nha_cung_cap(ma_nha_cung_cap)
);

-- HOÀNG: NGƯỜI DÙNG
CREATE TABLE IF NOT EXISTS doc_gia (
  ma_doc_gia INT AUTO_INCREMENT PRIMARY KEY,
  ho_ten VARCHAR(100) NOT NULL,
  so_dien_thoai VARCHAR(15),
  ngay_sinh DATE,
  gioi_tinh VARCHAR(10),
  dia_chi VARCHAR(255),
  email VARCHAR(100) UNIQUE,
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'HOAT_DONG'
);

CREATE TABLE IF NOT EXISTS tai_khoan (
  ma_tai_khoan INT AUTO_INCREMENT PRIMARY KEY,
  ten_dang_nhap VARCHAR(50) NOT NULL UNIQUE,
  mat_khau VARCHAR(255) NOT NULL,
  quyen VARCHAR(20) NOT NULL DEFAULT 'DOC_GIA',
  ma_doc_gia INT UNIQUE,
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'HOAT_DONG',
  FOREIGN KEY (ma_doc_gia) REFERENCES doc_gia(ma_doc_gia)
);

-- gia_tri: con số để code Java đọc, nội quy chỉ có chữ thì để trống
CREATE TABLE IF NOT EXISTS noi_quy (
  ma_noi_quy INT AUTO_INCREMENT PRIMARY KEY,
  ten_noi_quy VARCHAR(150) NOT NULL UNIQUE,
  noi_dung VARCHAR(500) NOT NULL,
  gia_tri INT CHECK (gia_tri >= 0)
);

-- TRƯỞNG NHÓM: MƯỢN TRẢ
CREATE TABLE IF NOT EXISTS phieu_muon (
  ma_phieu_muon INT AUTO_INCREMENT PRIMARY KEY,
  ma_doc_gia INT NOT NULL,
  ngay_muon DATE NOT NULL,
  han_tra DATE NOT NULL,
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'DANG_MUON',
  FOREIGN KEY (ma_doc_gia) REFERENCES doc_gia(ma_doc_gia)
);

CREATE TABLE IF NOT EXISTS chi_tiet_phieu_muon (
  ma_phieu_muon INT NOT NULL,
  ma_sach INT NOT NULL,
  so_luong INT NOT NULL DEFAULT 1 CHECK (so_luong > 0),
  PRIMARY KEY (ma_phieu_muon, ma_sach),
  FOREIGN KEY (ma_phieu_muon) REFERENCES phieu_muon(ma_phieu_muon) ON DELETE CASCADE,
  FOREIGN KEY (ma_sach) REFERENCES sach(ma_sach)
);

CREATE TABLE IF NOT EXISTS phieu_tra (
  ma_phieu_tra INT AUTO_INCREMENT PRIMARY KEY,
  ma_phieu_muon INT NOT NULL,
  ngay_tra DATE NOT NULL,
  FOREIGN KEY (ma_phieu_muon) REFERENCES phieu_muon(ma_phieu_muon)
);

CREATE TABLE IF NOT EXISTS chi_tiet_phieu_tra (
  ma_phieu_tra INT NOT NULL,
  ma_sach INT NOT NULL,
  tinh_trang VARCHAR(20) NOT NULL DEFAULT 'BINH_THUONG',
  so_luong INT NOT NULL DEFAULT 1 CHECK (so_luong > 0),
  PRIMARY KEY (ma_phieu_tra, ma_sach, tinh_trang),
  FOREIGN KEY (ma_phieu_tra) REFERENCES phieu_tra(ma_phieu_tra) ON DELETE CASCADE,
  FOREIGN KEY (ma_sach) REFERENCES sach(ma_sach)
);

CREATE TABLE IF NOT EXISTS vi_pham (
  ma_vi_pham INT AUTO_INCREMENT PRIMARY KEY,
  ma_phieu_muon INT NOT NULL,
  ma_noi_quy INT NOT NULL,
  ghi_chu VARCHAR(255),
  tien_phat DECIMAL(12,0) NOT NULL DEFAULT 0,
  da_nop TINYINT(1) NOT NULL DEFAULT 0,
  FOREIGN KEY (ma_phieu_muon) REFERENCES phieu_muon(ma_phieu_muon),
  CONSTRAINT fk_vi_pham_noi_quy FOREIGN KEY (ma_noi_quy) REFERENCES noi_quy(ma_noi_quy)
);

-- NAM: YÊU CẦU CỦA ĐỘC GIẢ
CREATE TABLE IF NOT EXISTS gio_sach (
  ma_doc_gia INT NOT NULL,
  ma_sach INT NOT NULL,
  so_luong INT NOT NULL DEFAULT 1 CHECK (so_luong > 0),
  PRIMARY KEY (ma_doc_gia, ma_sach),
  FOREIGN KEY (ma_doc_gia) REFERENCES doc_gia(ma_doc_gia),
  FOREIGN KEY (ma_sach) REFERENCES sach(ma_sach)
);

CREATE TABLE IF NOT EXISTS dat_sach (
  ma_dat_sach INT AUTO_INCREMENT PRIMARY KEY,
  ma_doc_gia INT NOT NULL,
  ma_sach INT NOT NULL,
  so_luong INT NOT NULL DEFAULT 1 CHECK (so_luong > 0),
  ngay_dat DATE NOT NULL,
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'CHO_DUYET',
  FOREIGN KEY (ma_doc_gia) REFERENCES doc_gia(ma_doc_gia),
  FOREIGN KEY (ma_sach) REFERENCES sach(ma_sach)
);

CREATE TABLE IF NOT EXISTS de_xuat (
  ma_de_xuat INT AUTO_INCREMENT PRIMARY KEY,
  ma_doc_gia INT NOT NULL,
  ten_sach VARCHAR(255) NOT NULL,
  ly_do VARCHAR(255),
  trang_thai VARCHAR(20) NOT NULL DEFAULT 'CHO_DUYET',
  FOREIGN KEY (ma_doc_gia) REFERENCES doc_gia(ma_doc_gia)
);

-- TÀI KHOẢN QUẢN LÝ ĐẦU TIÊN: admin / admin123
-- SHA2(..., 256) cho ra đúng chuỗi mà MatKhau.bam tạo trong Java
INSERT IGNORE INTO tai_khoan (ten_dang_nhap, mat_khau, quyen) VALUES
('admin', SHA2('admin123', 256), 'ADMIN');

-- NỘI QUY BAN ĐẦU (code Java tìm theo mã 1 đến 5 nên không đổi mã)
INSERT IGNORE INTO noi_quy (ma_noi_quy, ten_noi_quy, noi_dung, gia_tri) VALUES
(1, 'Số sách mượn tối đa', 'Mỗi độc giả được giữ tối đa 3 cuốn cùng lúc', 3),
(2, 'Số ngày mượn tối đa', 'Mỗi lần mượn không quá 14 ngày', 14),
(3, 'Phạt trả muộn', 'Trả muộn bị phạt 5000 đồng mỗi ngày', 5000),
(4, 'Giữ gìn sách', 'Không viết, vẽ, xé hoặc làm bẩn sách', NULL),
(5, 'Không làm mất sách', 'Làm mất sách phải đền tiền cho thư viện', NULL);
