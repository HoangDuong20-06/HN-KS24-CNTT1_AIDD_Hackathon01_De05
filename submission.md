# PHIẾU NỘP BÀI – HACKATHON 01

- **Mã đề:** 05
- **Họ và tên:**
- **Lớp:**
- **Link repository GitHub:**
- **Hệ điều hành:** Windows 11
- **Phiên bản Java, Node.js:** Java 17.0.19, Node.js 22.18.0

---

## 1. Tài liệu chuẩn bị trước khi giao việc cho agent (mục 4.5)

Ghi đường dẫn các tệp quy ước dự án, đặc tả và kế hoạch trong repository (giảng viên chấm trực tiếp trên các tệp này). Ghi rõ tệp và mục chứa quyết định của bạn về trường hợp tăng suất sau giờ chốt bếp (mục 4.3):

```text
AGENTS.md
docs/SPEC.md
docs/PLAN.md
Quyết định tăng suất sau giờ chốt bếp nằm ở mục 4.3 của docs/SPEC.md,
tiểu mục “Quyết định giờ chốt bếp”.
```

---

## 2. Bằng chứng chạy thật – mục 4.1 (Sửa lỗi tạo đơn, lọc theo ngày giao, xác nhận đơn)

Ghi đầu vào và kết quả chạy thật: ca thành công và ca lỗi (VD: tạo đơn vượt số suất còn lại, tạo đơn bằng đúng số suất còn lại, lọc ngày `2026-12-18` kèm trạng thái, ngày sai, xác nhận đơn đã qua ngày giao, xác nhận đơn không tồn tại).

Chạy `scripts/Test-Api.ps1` bằng Windows PowerShell với Backend chạy qua Gradle Wrapper trên MySQL 8.0.45 tách riêng, nạp `init.sql` gốc. Dưới đây là các kết quả rút gọn từ [log HTTP và SQL](docs/PHASE5-API.md).

```text
POST /api/orders {"menuItemId":4,"companyName":"Phase 5 API QA","deliveryDate":"2026-12-19","quantity":10}
-> 409 {"error":"Not enough remaining portions (5 left)"}
POST /api/orders {"menuItemId":4,"companyName":"Phase 5 API QA","deliveryDate":"2026-12-19","quantity":5}
-> 201 order.id=23, quantity=5, status=PENDING
GET /api/orders?date=2026-12-18 -> 200, IDs 5,6,7,8
GET /api/orders?date=2026-12-18&status=PENDING -> 200, IDs 5,7
GET /api/orders?date=2026-13-01 -> 400
POST /api/orders/2/confirm -> 200, CONFIRMED (deliveryDate=2026-12-16)
POST /api/orders/24/confirm -> 409, đơn PENDING thử nghiệm giao 2026-12-14
POST /api/orders/999999/confirm -> 404
```

---

## 3. Bằng chứng chạy thật – mục 4.2 (Tăng suất và lịch sử)

Ghi các ca: thêm 1–10 suất, thêm từ 11 suất, thêm vượt số suất còn lại, tăng suất lần 3, số suất mới sai, đơn đã tới ngày giao, xem lịch sử.

Cùng lượt chạy PowerShell, sau các phép thử mục 4.1. ID #30–#32 là đơn tạo trong lượt kiểm thử. [Request, phản hồi đầy đủ và truy vấn MySQL](docs/PHASE5-API.md).

```text
POST /api/orders/5/quantity {"newQuantity":46} -> 409, còn 5 suất
POST /api/orders/5/quantity {"newQuantity":45} -> 200, fee=225000
GET /api/orders/5/history -> 200, 40 -> 45 suất, addedQuantity=5, fee=225000, changedDate=2026-12-16
POST /api/orders/30/quantity {"newQuantity":15} -> 200, thêm 10, fee=450000
POST /api/orders/30/quantity {"newQuantity":30} -> 200, thêm 15, fee=652500
POST /api/orders/30/quantity {"newQuantity":31} -> 409, lần thứ ba
POST /api/orders/31/quantity {"newQuantity":16} -> 200, thêm 11, fee=490500
POST /api/orders/32/quantity {"newQuantity":35} -> 200, thêm 30, fee=1260000
POST /api/orders/5/quantity {"newQuantity":41.5} -> 400 (thử trước khi tăng thành công)
POST /api/orders/1/quantity {"newQuantity":31} -> 409, đã tới ngày giao
SQL quantity_change_logs WHERE order_id=5 -> 5,40,45,5,225000,2026-12-16
```

---

## 4. Bằng chứng chạy thật – mục 4.3 (Giao đơn và báo cáo)

Ghi các ca: giao đúng giờ, phí dịch vụ chạm trần, giao trễ từ 30 phút, số phút trễ sai, giao đơn chưa xác nhận hoặc chưa tới ngày giao, tăng suất sau giờ chốt bếp (theo quyết định của bạn), báo cáo một ngày, báo cáo sai tham số.

Báo cáo seed được gọi trước khi bổ sung các món và đơn QA. ID #34–#36 là fixture trên bản MySQL tách riêng. [Log API và SQL](docs/PHASE5-API.md) · [Luồng React qua Vite](docs/PHASE5-UI.md).

```text
GET /api/reports/daily?date=2026-12-15 -> 200, 4 đơn, 100 suất, 40%, doanh thu 5338000
GET /api/reports/daily -> 400
POST /api/orders/1/deliver {"lateMinutes":-1} -> 400
POST /api/orders/3/deliver {"lateMinutes":0} -> 409, chưa tới ngày giao
POST /api/orders/17/deliver {"lateMinutes":0} -> 409, đơn chưa xác nhận
POST /api/orders/1/deliver (không body) -> 200, lateMinutes=0, serviceFee=68000, vatAmount=113000, totalAmount=1531000
POST /api/orders/2/deliver {"lateMinutes":29} -> 200, serviceFee=50000
POST /api/orders/34/deliver {"lateMinutes":30} -> 200, serviceFee=0
POST /api/orders/35/deliver {} -> 200, tạm tính 1224000, serviceFee=62000
POST /api/orders/36/deliver {"lateMinutes":0} -> 200, tạm tính 3200000, serviceFee=150000
POST /api/orders/3/quantity {"newQuantity":26} -> 409 {"error":"Kitchen cutoff has passed"}
```

---

## 5. Phản biện mã agent – mục 4.4 (`sample-agent.diff`)

Bảng này đối chiếu trực tiếp mã trong `sample-agent.diff` với đề. Hậu quả của patch được suy ra từ mã. Các ca kiểm trên bản đã sửa có trong [log trên MySQL](docs/PHASE5-API.md).

| STT | Đoạn mã lỗi | Hậu quả khi chạy thật (ví dụ bằng dữ liệu mẫu) | Cách sửa đúng |
|---|---|---|---|
| 1 | Dòng 236, nhánh có `date` gọi `findByDeliveryDateOrderByIdAsc(date)` rồi bỏ qua bộ lọc `status` ở nhánh `else`. | Với `date=2026-12-18&status=PENDING`, patch sẽ giữ cả #6 CONFIRMED và #8 CANCELLED. Kết quả đúng đã kiểm chỉ gồm #5 và #7. | Áp dụng cả hai điều kiện bằng AND khi cùng có tham số, giữ thứ tự ID tăng dần. |
| 2 | Dòng 264, `menuItem.setDailyLimit(menuItem.getDailyLimit() - usedBoxes)` trong `remainingBoxes()`. | Khi tăng #5 từ 40 lên 45 suất, món #1 có giới hạn 60 và đã giữ 55. Patch gán giới hạn còn 5 lên entity đang được quản lý trong transaction, có thể ghi ngược 5 vào MySQL và làm sai công suất ngày khác. | Trả `max(0, dailyLimit - usedBoxes)` từ phép tính cục bộ. Kiểm lại menu sau lần tăng, món #1 vẫn phải có `dailyLimit=60`. |
| 3 | Dòng 316, `order.getDeliveryDate().isBefore(today)` khi tăng suất. | Đơn #1 CONFIRMED giao đúng TODAY có 30 suất. Patch cho qua kiểm tra ngày khi gửi `newQuantity=31` và món vẫn còn chỗ. Bản hiện tại trả 409 với request này trước khi giao. | Từ chối khi `!deliveryDate.isAfter(today)`, tức ngày giao nhỏ hơn hoặc bằng TODAY. |

---

## 6. Git, phạm vi sửa và build (mục 4.5)

Lịch sử cục bộ được lập sau khi hoàn thành các phase. Commit đầu lấy từ ZIP starter-kit gốc và bỏ tệp `.env`. Các commit tiếp theo chia thay đổi thật theo tài liệu, backend, frontend và kiểm thử. Kết quả Git bên dưới chốt ở HEAD `e3f4758` trước khi ghi bằng chứng Phase 6.

```text
$ git log --oneline e3f4758
e3f4758 docs: record local submission and Git verification
a859224 test: record API, database, and browser verification
970dbbe feat: add React order workflows and pagination
ff0724f feat: implement order capacity, delivery, and daily reporting APIs
8dbd724 docs: add project rules, specification, and delivery plan
dfa3402 chore: import original CateringBox starter kit

$ git diff --stat dfa3402 e3f4758
 .gitignore                                         |   4 +
 AGENTS.md                                          |  11 +
 .../java/com/cateringbox/config/CorsConfig.java    |   2 +-
 .../java/com/cateringbox/config/JacksonConfig.java |  28 ++
 .../controller/MealOrderController.java            |  34 +-
 .../cateringbox/controller/ReportController.java   |  23 ++
 .../com/cateringbox/dto/ChangeQuantityRequest.java |   3 +
 .../cateringbox/dto/ChangeQuantityResponse.java    |   7 +
 .../com/cateringbox/dto/DailyReportResponse.java   |   6 +
 .../com/cateringbox/dto/DeliverOrderRequest.java   |  24 ++
 .../exception/GlobalExceptionHandler.java          |   6 +
 .../com/cateringbox/model/QuantityChangeLog.java   |  62 ++++
 .../repository/MealOrderRepository.java            |  36 +++
 .../cateringbox/repository/MenuItemRepository.java |  12 +
 .../repository/QuantityChangeLogRepository.java    |   9 +
 .../com/cateringbox/service/MealOrderService.java  | 212 +++++++++++--
 .../src/main/resources/application.properties      |   2 +-
 cateringbox-order/frontend/src/App.jsx             | 345 +++++++++++++++++++--
 cateringbox-order/frontend/src/api/ordersApi.js    |  36 ++-
 cateringbox-order/frontend/src/styles.css          |  11 +
 docs/PHASE2-TESTS.md                               |  49 +++
 docs/PHASE3-TESTS.md                               |  74 +++++
 docs/PHASE4-TESTS.md                               |  71 +++++
 docs/PHASE5-API.md                                 | 213 +++++++++++++
 docs/PHASE5-QA.md                                  |  68 ++++
 docs/PHASE5-UI.md                                  | 244 +++++++++++++++
 docs/PLAN.md                                       | 101 ++++++
 docs/SPEC.md                                       |  70 +++++
 scripts/Test-Api.ps1                               | 238 ++++++++++++++
 submission.md                                      | 111 +++++--
 30 files changed, 2042 insertions(+), 70 deletions(-)

$ git status --short
(không có đầu ra)

$ .\gradlew.bat --offline --no-daemon build test
> Task :test NO-SOURCE
BUILD SUCCESSFUL in 11s

$ npm run build
vite v5.4.21 building for production...
✓ 32 modules transformed.
✓ built in 807ms
```

Kiểm tra cuối dùng Java 17.0.19 và Gradle Wrapper 8.10.2. Backend đang chạy cục bộ đọc được 6 món, 24 đơn hiện có và trả `today=2026-12-16` qua `GET /api/health`. Báo cáo 15/12/2026 trả 4 đơn, 100 suất, tỷ lệ 40% và 5.338.000 VND. Bằng chứng riêng ở mục 2–4 dùng bộ mẫu tách riêng.

Phạm vi thay đổi gồm Backend, React, tài liệu, script kiểm thử và phiếu nộp. `init.sql`, `sample-agent.diff` và lockfile frontend giữ nguyên. `git ls-files` và kiểm tra lịch sử cục bộ xác nhận không track `.env`, `backend/build/`, `backend/.gradle/`, `frontend/node_modules/` và `frontend/dist/`. Phase 6 bổ sung README và cập nhật tài liệu bàn giao.
