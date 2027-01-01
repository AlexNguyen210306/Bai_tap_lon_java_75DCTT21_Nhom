# Phân công nhóm: Quản lý thư viện

Project: `QuanLyThuVien`. Database: `quanlythuvien_moi`.
Mỗi người làm trọn 3 phần, từ màn hình đến câu lệnh SQL.
Phần nào cũng đủ thêm, xem, sửa, xóa và tìm kiếm.

| Người | Họ tên | Phần phụ trách | Gói code | Tên nhánh |
|---|---|---|---|---|
| 1 | Ngân | Thể loại, tác giả, nhà xuất bản | `danh_muc_sach` | `Danh_Muc_Sach` |
| 2 | Hào | Sách, kệ sách, nhà cung cấp | `kho_sach` | `Kho_sach` |
| 3 | Hoàng | Độc giả, nội quy, tài khoản | `nguoi_dung` | `Nguoi_Dung` |
| 4 | (điền tên trưởng nhóm) | Phiếu mượn, phiếu trả, vi phạm | `muon_tra` | `Muon_Tra` |
| 5 | Nam | Giỏ sách, đặt sách, đề xuất sách | `yeu_cau_cua_doc_gia` | `Yeu_Cau_Cua_Doc_Gia` |

Trưởng nhóm là người 4, làm thêm gói `chung` và gộp code vào `main`.

## Quy ước đặt tên file

Mỗi phần có 3 file, viết hoa chữ cái đầu của từng từ, không dấu, không cách:

| Tên file | Chứa gì | Ví dụ |
|---|---|---|
| Tên phần | Dữ liệu của một dòng trong bảng | `TheLoai.java` |
| Tên phần + `DAO` | Câu lệnh SQL | `TheLoaiDAO.java` |
| Tên phần + `Panel` | Màn hình | `TheLoaiPanel.java` và `TheLoaiPanel.form` |

Màn hình luôn có hai file `.java` và `.form`, phải commit cả hai.
Tên gói giống tên nhánh nhưng viết thường hết, ví dụ nhánh `Danh_Muc_Sach` thì gói là `danh_muc_sach`. Tên bảng trong database viết thường, nối bằng dấu gạch dưới, ví dụ `the_loai`.

## File của từng người

| Người | Phần | Dữ liệu | Câu lệnh SQL | Màn hình | Bảng |
|---|---|---|---|---|---|
| 1. Ngân | Thể loại | `TheLoai` | `TheLoaiDAO` | `TheLoaiPanel` | `the_loai` |
| 1. Ngân | Tác giả | `TacGia` | `TacGiaDAO` | `TacGiaPanel` | `tac_gia` |
| 1. Ngân | Nhà xuất bản | `NhaXuatBan` | `NhaXuatBanDAO` | `NhaXuatBanPanel` | `nha_xuat_ban` |
| 2. Hào | Sách | `Sach` | `SachDAO` | `SachPanel` | `sach` |
| 2. Hào | Kệ sách | `KeSach` | `KeSachDAO` | `KeSachPanel` | `ke_sach` |
| 2. Hào | Nhà cung cấp | `NhaCungCap` | `NhaCungCapDAO` | `NhaCungCapPanel` | `nha_cung_cap` |
| 3. Hoàng | Độc giả | `DocGia` | `DocGiaDAO` | `DocGiaPanel` | `doc_gia` |
| 3. Hoàng | Nội quy | `NoiQuy` | `NoiQuyDAO` | `NoiQuyPanel` | `noi_quy` |
| 3. Hoàng | Tài khoản | `TaiKhoan` | `TaiKhoanDAO` | `TaiKhoanPanel` | `tai_khoan` |
| 4. Trưởng nhóm | Phiếu mượn | `Model_PhieuMuon` | `Dao_PhieuMuon` | `UI_PhieuMuonPanel` | `phieu_muon`, `chi_tiet_phieu_muon` |
| 4. Trưởng nhóm | Phiếu trả | `Model_PhieuTra` | `Dao_PhieuTra` | `UI_PhieuTraPanel` | `phieu_tra`, `chi_tiet_phieu_tra` |
| 4. Trưởng nhóm | Vi phạm | `Model_ViPham` | `Dao_ViPham` | `UI_ViPhamPanel` | `vi_pham` |
| 5. Nam | Giỏ sách | `GioSach` | `GioSachDAO` | `GioSachPanel` | `gio_sach` |
| 5. Nam | Đặt sách | `DatSach` | `DatSachDAO` | `DatSachPanel` | `dat_sach` |
| 5. Nam | Đề xuất sách | `DeXuat` | `DeXuatDAO` | `DeXuatPanel` | `de_xuat` |

## File dùng chung: chỉ trưởng nhóm sửa

- `src/chung`: `DBConnect`, `TienIch`, `MatKhau`, `Phien`, `UI_MainFrame` (màn hình đăng nhập dùng `UI_DangNhapFrame` của Hoàng)
- `database/quanlythuvien_moi.sql`: tạo bảng và dữ liệu mẫu
- Thư mục `nbproject`, `lib`

`DBConnect` là nơi duy nhất kết nối tới MySQL. File DAO chỉ gọi `DBConnect.getConnection()`.
Cần đổi file nào ở đây thì nhắn trưởng nhóm trước.

## Chỗ các phần nối với nhau

- Sách (Hào) cần thể loại, tác giả, nhà xuất bản của Ngân.
- Phiếu mượn (trưởng nhóm) cần sách của Hào, độc giả của Hoàng, và đọc số sách, số ngày mượn tối đa từ nội quy của Hoàng.
- Vi phạm (trưởng nhóm) chọn nội quy bị vi phạm từ phần nội quy của Hoàng.
- Giỏ sách, đặt sách, đề xuất (Nam) cần độc giả của Hoàng. Giỏ sách và đặt sách cần thêm sách của Hào.
- Yêu cầu đặt sách đã duyệt (Nam) thì trưởng nhóm lập phiếu mượn.

Nội quy mã 1 đến 5 có sẵn trong database và được code dùng, nên chỉ sửa, không xóa.

## Cách làm việc hằng ngày trên GitHub Desktop

1. Lần đầu: bấm **Fetch origin**, rồi chọn nhánh của mình ở **Current branch** theo bảng trên.
2. Trước khi sửa: bấm **Fetch origin**, sau đó chọn **Branch → Update from main**.
3. Sửa code trong gói của mình và chạy thử.
4. Ghi việc đã làm vào ô **Summary**, bấm **Commit**, rồi bấm **Push origin**.
5. Xong một phần: chọn **Branch → Create pull request** để trưởng nhóm xem và gộp vào `main`.

## Việc cần làm

- [ ] Trưởng nhóm: viết xong gói `chung`, đưa file `.sql` vào `database`, push lên `main`
- [ ] Mỗi người: thử đủ thêm, xem, sửa, xóa, tìm kiếm ở phần mình, cả khi nhập sai
- [ ] Mỗi người: tự giải thích được một luồng ở phần mình, từ lúc bấm nút, kiểm tra dữ liệu,
      gọi DAO, chạy câu lệnh SQL đến lúc bảng tải lại
