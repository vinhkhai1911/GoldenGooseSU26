BANNER VIDEO
============

Trang cửa hàng (public-shop.html) có một banner video.

- Thả file video của bạn vào đây với tên: banner.mp4
  Đường dẫn web sẽ là: /videos/banner.mp4

- Nếu chưa có file video, banner vẫn hiển thị đẹp nhờ ảnh "poster"
  (đang dùng ảnh sneaker từ Unsplash) + lớp phủ gradient.

Gợi ý: dùng video ngắn 10-20 giây, đã nén (mp4/H.264), < 8MB,
quay cận cảnh giày hoặc người mang giày để hợp tông thương hiệu.

Bạn cũng có thể thay ảnh banner trong các file:
  frontend/templates/khach-hang/public-shop.html
  frontend/templates/khach-hang/dashboard.html
(đổi URL trong thuộc tính background-image / poster sang ảnh của bạn,
ví dụ đặt ảnh tại frontend/static/images/banners/ rồi trỏ /images/banners/ten-anh.jpg).
