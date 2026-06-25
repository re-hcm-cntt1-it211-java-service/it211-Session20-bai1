# BT1 - Employee Management System

Dự án triển khai xác thực Stateless bằng JWT với 2 loại token:

- Access Token dùng để gọi API nghiệp vụ, thời gian sống ngắn.
- Refresh Token dùng để xin cấp lại Access Token mới, thời gian sống dài hơn.

Khác biệt cốt lõi:

- Mục đích: Access Token phục vụ truy cập tức thời, Refresh Token phục vụ duy trì phiên đăng nhập.
- Vòng đời: Access Token nên ngắn để giảm thiệt hại khi lộ lọt; Refresh Token dài hơn vì ít được gửi đi hơn.
- Lưu trữ phía client: Access Token nên giữ ở nơi an toàn và ngắn hạn; Refresh Token nên lưu ở vị trí an toàn hơn, ưu tiên HTTP only cookie nếu triển khai thực tế.

Rủi ro và cách phòng ngự:

- Nếu lộ Access Token, kẻ tấn công có thể gọi API cho tới khi token hết hạn. Hệ thống giảm rủi ro bằng cách lưu token trong DB và kiểm tra cờ `revoked`, nhờ đó token bị đăng xuất sẽ vô hiệu ngay dù JWT chưa hết hạn.
- Nếu lộ Refresh Token, kẻ tấn công có thể xin Access Token mới nhiều lần. Hệ thống xử lý bằng cách lưu Refresh Token trong DB, kiểm tra `revoked` và `expired`, đồng thời đánh dấu toàn bộ token đang còn hiệu lực thành thu hồi khi người dùng đăng xuất.

Tài khoản mẫu:

- `admin` / `123456`
- `hr` / `123456`
