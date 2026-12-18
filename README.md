# CateringBox · Hackathon 01 · Đề 05

CateringBox quản lý đơn suất ăn theo ngày giao. Nhân viên có thể tạo và xác nhận đơn, tăng suất theo công suất còn lại, xem lịch sử, giao đơn và xem báo cáo ngày.

Dự án dùng Java 17, Spring Boot 3.3.5, Gradle Wrapper, MySQL 8, React 18, Vite 5 và Node.js.

## Cấu hình và khởi tạo MySQL

Từ thư mục `starter-kit`, chạy trong PowerShell.

```powershell
cd cateringbox-order
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

Mở `.env` và điền thông tin MySQL cục bộ vào `DB_URL`, `DB_USERNAME` và `DB_PASSWORD`. Giữ `CATERINGBOX_TODAY=2026-12-16` theo đề. File `.env` là cấu hình cục bộ đã được Git ignore.

Để tạo bộ dữ liệu mẫu, dừng backend rồi mở MySQL CLI từ thư mục `cateringbox-order`. Thay `root` bằng tài khoản MySQL của bạn nếu cần.

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p
```

**`init.sql` xoá và tạo lại `cateringbox_db`.** Chỉ chạy trên máy thử khi database chưa tồn tại hoặc đã xác nhận đây là bản mẫu được phép xoá. Trong MySQL CLI, chạy lệnh sau. Có thể mở cùng tệp bằng MySQL Workbench nếu MySQL CLI chưa có trong PATH.

```sql
SOURCE database/init.sql;
```

## Chạy ứng dụng

Mở hai terminal riêng từ thư mục `starter-kit`. Đặt `JAVA_HOME` trỏ đến JDK 17 cho terminal backend.

**Backend**

```powershell
cd cateringbox-order/backend
.\gradlew.bat bootRun
```

Chạy lệnh từ đúng thư mục `backend` để Spring Boot đọc `.env`. [Kiểm tra API health](http://localhost:8080/api/health).

**Frontend**

```powershell
cd cateringbox-order/frontend
npm install
npm run dev
```

Nếu PowerShell chặn `npm.ps1`, dùng `npm.cmd install` và `npm.cmd run dev`. Giữ cả hai terminal chạy rồi mở [CateringBox](http://localhost:5173). Vite chuyển tiếp các request `/api` đến backend cổng 8080.

## API chính

| Phương thức và đường dẫn | Chức năng |
| --- | --- |
| `GET /api/health` | Kiểm tra backend và ngày hệ thống |
| `GET /api/menu-items` | Danh sách món và công suất |
| `GET /api/orders?status=&date=` | Danh sách đơn, lọc trạng thái và ngày giao |
| `POST /api/orders` | Tạo đơn |
| `POST /api/orders/{id}/confirm` | Xác nhận đơn |
| `POST /api/orders/{id}/quantity` | Tăng số suất |
| `GET /api/orders/{id}/history` | Xem lịch sử tăng suất |
| `POST /api/orders/{id}/deliver` | Giao đơn, tính phí dịch vụ và VAT |
| `GET /api/reports/daily?date=YYYY-MM-DD` | Báo cáo theo ngày giao |

[Đặc tả nghiệp vụ](docs/SPEC.md) · [Kế hoạch](docs/PLAN.md) · [Phiếu nộp](submission.md)
