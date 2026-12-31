-- Câu SQL của Nam, dùng trong các DAO.
-- Dấu ? được truyền bằng PreparedStatement trong Java.
-- Tệp này lưu câu lệnh để đọc và đối chiếu.

-- GioSachDAO
INSERT INTO gio_sach (ma_doc_gia, ma_sach, so_luong) VALUES (?, ?, ?);
UPDATE gio_sach SET so_luong = ? WHERE ma_doc_gia = ? AND ma_sach = ?;
DELETE FROM gio_sach WHERE ma_doc_gia = ? AND ma_sach = ?;
SELECT * FROM gio_sach WHERE ma_doc_gia = ?;

-- DatSachDAO
INSERT INTO dat_sach (ma_doc_gia, ma_sach, so_luong, ngay_dat, trang_thai) VALUES (?, ?, ?, ?, ?);
UPDATE dat_sach SET ma_doc_gia = ?, ma_sach = ?, so_luong = ?, ngay_dat = ?, trang_thai = ? WHERE ma_dat_sach = ?;
DELETE FROM dat_sach WHERE ma_dat_sach = ?;
SELECT * FROM dat_sach WHERE ma_doc_gia = ?;

-- DeXuatDAO
INSERT INTO de_xuat (ma_doc_gia, ten_sach, ly_do, trang_thai) VALUES (?, ?, ?, ?);
UPDATE de_xuat SET ma_doc_gia = ?, ten_sach = ?, ly_do = ?, trang_thai = ? WHERE ma_de_xuat = ?;
DELETE FROM de_xuat WHERE ma_de_xuat = ?;
SELECT * FROM de_xuat WHERE ma_doc_gia = ?;
