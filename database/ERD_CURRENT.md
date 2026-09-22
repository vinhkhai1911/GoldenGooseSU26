# ERD hiện tại — GoldenGooseSU26

Tài liệu này phản ánh schema ứng dụng đang sử dụng: `GoldenGoose_SU26.sql`, các migration trong `database/`, các `*SchemaInitializer` được chạy khi ứng dụng Spring Boot khởi động và bảng lịch sử được tạo bởi service. ERD sử dụng tên nghiệp vụ hiện tại: **Hãng**. Các cột có hậu tố `FK` là khóa ngoại; `PK` là khóa chính.

> Lưu ý: SQL Server cục bộ không phản hồi khi kiểm tra ngày 24/08/2026. Vì vậy đây là ERD chuẩn theo source-of-truth của dự án, bao gồm cả các bảng do ứng dụng tự bổ sung lúc khởi động.

## 1. Hãng, sản phẩm, tồn kho và khuyến mãi

```mermaid
erDiagram
    hang ||--o{ san_pham : "id_hang (legacy)"
    kieu_dang ||--o{ san_pham : "id_kieu_dang (legacy)"
    san_pham ||--o{ hinh_anh_san_pham : "id_san_pham"
    san_pham ||--o{ san_pham_chi_tiet : "id_san_pham"
    kich_thuoc ||--o{ san_pham_chi_tiet : "id_kich_thuoc"
    mau_sac ||--o{ san_pham_chi_tiet : "id_mau_sac"
    kieu_dang ||--o{ san_pham_chi_tiet : "id_kieu_dang"
    chat_lieu ||--o{ san_pham_chi_tiet : "id_chat_lieu"
    san_pham ||--o{ san_pham_hang : "id_san_pham"
    hang ||--o{ san_pham_hang : "id_hang"
    san_pham ||--o{ san_pham_kieu_dang : "id_san_pham"
    kieu_dang ||--o{ san_pham_kieu_dang : "id_kieu_dang"
    san_pham_chi_tiet ||--o{ lich_su_kho : "id_spct"
    dot_giam_gia ||--o{ giam_gia_san_pham : "id_dot_giam_gia"
    san_pham ||--o{ giam_gia_san_pham : "id_san_pham"
    dot_giam_gia ||--o{ dot_giam_gia_san_pham_chi_tiet : "id_dot_giam_gia"
    san_pham_chi_tiet ||--o{ dot_giam_gia_san_pham_chi_tiet : "id_spct"
    ma_giam_gia ||--o{ ma_giam_gia_san_pham_chi_tiet : "id_ma_giam_gia"
    san_pham_chi_tiet ||--o{ ma_giam_gia_san_pham_chi_tiet : "id_spct"

    hang { int id_hang PK string ten_hang }
    kieu_dang { int id_kieu_dang PK string ten_kieu_dang }
    chat_lieu { int id_chat_lieu PK string ten_chat_lieu }
    kich_thuoc { int id_kich_thuoc PK string ten_kich_thuoc }
    mau_sac { int id_mau_sac PK string ten_mau }
    san_pham { int id_san_pham PK int id_hang FK int id_kieu_dang FK string ten_san_pham decimal gia_goc }
    san_pham_chi_tiet { int id_spct PK int id_san_pham FK int id_kich_thuoc FK int id_mau_sac FK int id_kieu_dang FK int id_chat_lieu FK int so_luong decimal gia_ban }
    hinh_anh_san_pham { int id_hinh_anh PK int id_san_pham FK string url }
    san_pham_hang { int id_san_pham PK_FK int id_hang PK_FK }
    san_pham_kieu_dang { int id_san_pham PK_FK int id_kieu_dang PK_FK }
    lich_su_kho { int id_lich_su_kho PK int id_spct FK string loai int so_luong datetime ngay_tao }
    dot_giam_gia { int id_dot_giam_gia PK string ma_dot string kieu_giam_gia decimal gia_tri_giam }
    giam_gia_san_pham { int id_giam_gia_san_pham PK int id_dot_giam_gia FK int id_san_pham FK }
    dot_giam_gia_san_pham_chi_tiet { int id_dot_giam_gia PK_FK int id_spct PK_FK }
    ma_giam_gia { int id_ma_giam_gia PK string ma_code string loai_ma string pham_vi_ap_dung decimal gia_tri_giam }
    ma_giam_gia_san_pham_chi_tiet { int id_ma_giam_gia PK_FK int id_spct PK_FK }
```

## 2. Khách hàng, giỏ hàng, đơn hàng và giao nhận

```mermaid
erDiagram
    vai_tro ||--o{ nguoi_dung : "id_vai_tro"
    nguoi_dung ||--o{ gio_hang : "id_nguoi_dung"
    gio_hang ||--o{ gio_hang_chi_tiet : "id_gio_hang"
    san_pham_chi_tiet ||--o{ gio_hang_chi_tiet : "id_spct"
    nguoi_dung ||--o{ hoa_don : "id_nguoi_dung"
    ma_giam_gia ||--o{ hoa_don : "id_ma_giam_gia"
    xa ||--o{ hoa_don : "id_xa_giao_hang"
    hoa_don ||--o{ hoa_don_chi_tiet : "id_hoa_don"
    san_pham_chi_tiet ||--o{ hoa_don_chi_tiet : "id_spct"
    ma_giam_gia ||--o{ ma_giam_gia_khach_hang : "id_ma_giam_gia"
    nguoi_dung ||--o{ ma_giam_gia_khach_hang : "id_nguoi_dung"
    ma_giam_gia ||--o{ lich_su_su_dung_ma_giam_gia : "id_ma_giam_gia"
    hoa_don ||--o{ lich_su_su_dung_ma_giam_gia : "id_hoa_don"
    hoa_don ||--o{ lich_su_hoa_don : "id_hoa_don"
    tinh ||--o{ huyen : "id_tinh"
    huyen ||--o{ xa : "id_huyen"
    nguoi_dung ||--o{ dia_chi_van_chuyen : "id_nguoi_dung"
    xa ||--o{ dia_chi_van_chuyen : "id_xa"

    vai_tro { int id_vai_tro PK string ten_vai_tro }
    nguoi_dung { int id_nguoi_dung PK int id_vai_tro FK string email string so_dien_thoai decimal so_du }
    gio_hang { int id_gio_hang PK int id_nguoi_dung FK string client_key string trang_thai }
    gio_hang_chi_tiet { int id_ghct PK int id_gio_hang FK int id_spct FK int so_luong decimal don_gia }
    hoa_don { int id_hoa_don PK int id_nguoi_dung FK int id_ma_giam_gia FK int id_xa_giao_hang FK decimal tong_tien decimal phi_van_chuyen string trang_thai_don }
    hoa_don_chi_tiet { int id_hdct PK int id_hoa_don FK int id_spct FK int so_luong decimal gia }
    ma_giam_gia_khach_hang { int id_ma_giam_gia PK_FK int id_nguoi_dung PK_FK }
    lich_su_su_dung_ma_giam_gia { int id_ls PK int id_ma_giam_gia FK int id_hoa_don FK datetime ngay_su_dung }
    lich_su_hoa_don { int id_ls_hd PK int id_hoa_don FK string trang_thai datetime ngay_cap_nhat }
    tinh { int id_tinh PK string ten_tinh }
    huyen { int id_huyen PK int id_tinh FK string ten_huyen }
    xa { int id_xa PK int id_huyen FK string ten_xa }
    dia_chi_van_chuyen { int id_dia_chi PK int id_nguoi_dung FK int id_xa FK string dia_chi_chi_tiet string so_dien_thoai }
```

## 3. Thanh toán, ví, đổi trả, chat và thông báo

```mermaid
erDiagram
    hoa_don ||--o{ lich_su_thanh_toan : "id_hoa_don"
    pt_thanh_toan ||--o{ lich_su_thanh_toan : "id_pttt"
    nguoi_dung ||--o{ nap_tien : "id_nguoi_dung"
    nguoi_dung ||--o{ rut_tien : "id_nguoi_dung"
    hoa_don ||--o{ yeu_cau_tra_hang : "id_hoa_don"
    nguoi_dung ||--o{ yeu_cau_tra_hang : "id_nguoi_dung"
    yeu_cau_tra_hang ||--o{ chi_tiet_tra_hang : "id_yeu_cau_tra_hang"
    hoa_don_chi_tiet ||--o{ chi_tiet_tra_hang : "id_hdct"
    yeu_cau_tra_hang ||--o{ lich_su_tra_hang : "id_yeu_cau_tra_hang"
    yeu_cau_tra_hang ||--o{ anh_minh_chung_tra_hang : "id_yeu_cau_tra_hang"
    chi_tiet_tra_hang ||--o{ san_pham_hoan_tra : "id_chi_tiet_tra_hang"
    san_pham_chi_tiet ||--o{ san_pham_hoan_tra : "id_spct"
    hoa_don ||--o{ doi_tra : "id_hoa_don (legacy)"
    nguoi_dung ||--o{ chat_conversation : "id_nguoi_dung"
    nguoi_dung ||--o{ chat_conversation : "assigned_agent_id"
    chat_conversation ||--o{ chat_message : "id_chat_conversation"
    nguoi_dung ||--o{ thong_bao : "id_nguoi_dung"

    pt_thanh_toan { int id_pttt PK string ten_pttt }
    lich_su_thanh_toan { int id_lstt PK int id_hoa_don FK int id_pttt FK decimal so_tien string trang_thai_thanh_toan }
    nap_tien { int id_nap_tien PK string ma_don int id_nguoi_dung FK decimal so_tien string trang_thai }
    rut_tien { int id_rut_tien PK string ma_yeu_cau int id_nguoi_dung FK decimal so_tien string trang_thai }
    yeu_cau_tra_hang { int id_yeu_cau_tra_hang PK string ma_yeu_cau int id_hoa_don FK int id_nguoi_dung FK decimal so_tien_hoan string trang_thai }
    chi_tiet_tra_hang { int id_chi_tiet_tra_hang PK int id_yeu_cau_tra_hang FK int id_hdct FK int so_luong decimal so_tien_hoan }
    lich_su_tra_hang { int id_lich_su_tra_hang PK int id_yeu_cau_tra_hang FK string trang_thai }
    anh_minh_chung_tra_hang { int id_anh_minh_chung PK int id_yeu_cau_tra_hang FK string duong_dan }
    san_pham_hoan_tra { int id_san_pham_hoan_tra PK int id_chi_tiet_tra_hang FK int id_spct FK int so_luong }
    doi_tra { int id_doi_tra PK int id_hoa_don FK string trang_thai }
    chat_conversation { int id_chat_conversation PK int id_nguoi_dung FK int assigned_agent_id FK string client_key }
    chat_message { int id_chat_message PK int id_chat_conversation FK string nguoi_gui string noi_dung }
    thong_bao { int id_thong_bao PK int id_nguoi_dung FK string client_key string loai_thong_bao }
```

## 4. Bảng cấu hình độc lập

```mermaid
erDiagram
    cau_hinh_van_chuyen { int id_cau_hinh PK string ma_khu_vuc decimal phi_tieu_chuan decimal phi_giao_nhanh }
    voucher_van_chuyen { int id_voucher_van_chuyen PK string ma_code decimal gia_tri_giam decimal gia_tri_don_toi_thieu }
```

## Ghi chú chuẩn hóa

- `san_pham.id_hang` và `san_pham.id_kieu_dang` là các FK cũ vẫn được code sử dụng; quan hệ nhiều-nhiều hiện hành tương ứng nằm ở `san_pham_hang` và `san_pham_kieu_dang`.
- Schema vật lý hiện dùng trực tiếp các tên `hang` và `san_pham_hang`.
- `giam_gia_san_pham` và `doi_tra` là bảng legacy còn có trong schema. Luồng đổi trả hiện tại dùng `yeu_cau_tra_hang` cùng các bảng chi tiết/lịch sử/minh chứng.
- `cau_hinh_van_chuyen` và `voucher_van_chuyen` chưa có FK nên được tách thành nhóm cấu hình độc lập.
