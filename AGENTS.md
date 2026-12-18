# Quy ước dự án CateringBox

- Tiếp tục trên starter-kit `cateringbox-order/`. Tái sử dụng mã, giao diện và API hiện có, không khởi tạo lại dự án.
- Giữ Java 17, Spring Boot 3.3.5, MySQL 8, React và Vite. Dùng Gradle Wrapper có sẵn. Tránh framework hoặc dependency không cần thiết.
- Giữ kiến trúc `controller` → `service` → `repository`, với `model` và `dto`. Controller xử lý giao tiếp HTTP, service thực thi nghiệp vụ, repository truy xuất dữ liệu. Đặt tên tệp, lớp, biến, hàm, bảng và cột mới bằng tiếng Anh có nghĩa.
- Lấy TODAY từ `CATERINGBOX_TODAY` trong `cateringbox-order/.env`, giữ giá trị `2026-12-16`. Mọi so sánh ngày nghiệp vụ dùng TODAY này.
- Không hardcode ID, ngày giao, tên món hay số liệu mẫu trong logic nghiệp vụ. Lấy giá, công suất và đơn hàng từ dữ liệu thực. Tiền dùng số nguyên VND và làm tròn theo [đặc tả](docs/SPEC.md).
- Lỗi API trả JSON `{"error":"..."}` và HTTP status theo đề (`400`, `404`, `409`). Giữ API và hành vi hiện có ngoài các thay đổi được yêu cầu.
- Giữ nguyên `sample-agent.diff` và dữ liệu seed trong `cateringbox-order/database/init.sql`. Chỉ chạy script reset khi đã xác nhận cơ sở dữ liệu đích là bản mẫu được phép xoá.
- Không commit `.env`, `build/`, `.gradle/`, `node_modules/`, `dist/` hoặc thông tin xác thực. Kiểm tra tệp staged trước khi commit, tránh đưa mật khẩu vào log hay phiếu nộp.
- Cuối mỗi phase, chạy `.\gradlew.bat build test` trong `backend/`, `npm run build` và `npm run test --if-present` trong `frontend/`, chạy ca kiểm thử của phase và xem `git status --short`, `git diff --check`, `git diff --stat`, `git diff` (kể cả phần staged nếu có). Cập nhật kết quả thực và hạng mục còn vướng trong [kế hoạch](docs/PLAN.md).
