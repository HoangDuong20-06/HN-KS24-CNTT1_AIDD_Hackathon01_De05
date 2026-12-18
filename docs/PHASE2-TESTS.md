# Log kiểm thử thực tế Phase 2 · Mục 4.1

Spring Boot chạy từ JAR được build bằng JDK 17.0.19 và Gradle Wrapper 8.10.2. Bộ kiểm tra dùng MySQL tách riêng, nạp `init.sql` gốc trước lượt chạy. Các dòng fixture và ID mới được sinh trong bản thử nghiệm. Đơn hàng trong phản hồi HTTP thành công được rút gọn còn các trường dùng để đối chiếu.

- Backend `.\gradlew.bat --offline --no-daemon build test` → `BUILD SUCCESSFUL`, `test NO-SOURCE`.
- Frontend `npm run build` → thành công với Vite 5.4.21. `npm run test --if-present` kết thúc thành công vì chưa có test script.

```text
MySQL 8.0.45 (127.0.0.1:33316), dữ liệu tách riêng từ init.sql gốc.
SELECT count(menu_items), count(meal_orders) -> 6, 22
GET /api/health -> HTTP 200 {"ok":true,"today":"2026-12-16"}
POST /api/orders {"menuItemId":4,"companyName":"Phase 2 test","deliveryDate":"2026-12-19","quantity":10} -> HTTP 409 {"error":"Not enough remaining portions (5 left)"}
SELECT COUNT(*), SUM(quantity) món 4, 2026-12-19 sau 409 -> 1, 25
POST /api/orders {"menuItemId":4,"companyName":"Phase 2 test","deliveryDate":"2026-12-19","quantity":5} -> HTTP 201 {"id":23,"deliveryDate":"2026-12-19","quantity":5,"baseAmount":200000,"status":"PENDING"}
SELECT COUNT(*), SUM(quantity) món 4, 2026-12-19 sau 201 -> 2, 30
GET /api/orders?date=2026-12-18 -> HTTP 200 {"ids":[5,6,7,8]}
GET /api/orders?status=PENDING&date=2026-12-18 -> HTTP 200 {"ids":[5,7]}
GET /api/orders?status=PENDING -> HTTP 200 {"ids":[2,4,5,7,9,17,21,23]}
GET /api/orders?date=2026-12-31 -> HTTP 200 {"ids":[]}
GET /api/orders?date=2026-13-01 -> HTTP 400 {"error":"date is not a valid calendar date"}
GET /api/orders?date=2026-02-30 -> HTTP 400 {"error":"date is not a valid calendar date"}
GET /api/orders?status=WRONG -> HTTP 400 {"error":"Invalid status filter"}
POST /api/orders/2/confirm -> HTTP 200 {"id":2,"deliveryDate":"2026-12-16","quantity":20,"baseAmount":1000000,"status":"CONFIRMED"}
SELECT status WHERE id=2 -> CONFIRMED
POST /api/orders/2/confirm -> HTTP 409 {"error":"Only pending orders can be confirmed"}
POST /api/orders/8/confirm -> HTTP 409 {"error":"Only pending orders can be confirmed"}
POST /api/orders/999999/confirm -> HTTP 404 {"error":"Order not found"}
POST /api/orders/abc/confirm -> HTTP 400 {"error":"Invalid id"}
POST /api/orders {"menuItemId":4,"companyName":"Phase 2 test","deliveryDate":"2026-12-19","quantity":4} -> HTTP 400 {"error":"quantity must be a whole number >= 5"}
POST /api/orders {"menuItemId":4,"companyName":"Phase 2 test","deliveryDate":"2026-12-16","quantity":5} -> HTTP 400 {"error":"deliveryDate must be after today"}
POST /api/orders {"menuItemId":4,"companyName":"Phase 2 test","deliveryDate":"2026-12-19","quantity":5.5} -> HTTP 400 {"error":"Invalid JSON payload"}
POST /api/orders {"menuItemId":4,"companyName":"Phase 2 test","deliveryDate":"2026-12-19","quantity":"5"} -> HTTP 400 {"error":"Invalid JSON payload"}
POST /api/orders {"menuItemId":4,"companyName":12,"deliveryDate":"2026-12-19","quantity":5} -> HTTP 400 {"error":"Invalid JSON payload"}
POST /api/orders {"menuItemId":"4","companyName":"Phase 2 test","deliveryDate":"2026-12-19","quantity":5} -> HTTP 400 {"error":"Invalid JSON payload"}
POST /api/orders { -> HTTP 400 {"error":"Invalid JSON payload"}
POST /api/orders {"menuItemId":2,"companyName":"Phase 2 test","deliveryDate":"2026-12-18","quantity":50} -> HTTP 201 {"id":24,"deliveryDate":"2026-12-18","quantity":50,"baseAmount":2500000,"status":"PENDING"}
Fixture bổ sung vào DB tách riêng: đơn PENDING #25, ngày 2026-12-15.
POST /api/orders/25/confirm -> HTTP 409 {"error":"deliveryDate is before today"}
Fixture bổ sung: món 4 có 26 suất DELIVERED ngày 2026-12-24.
POST /api/orders {"menuItemId":4,"companyName":"Phase 2 test","deliveryDate":"2026-12-24","quantity":5} -> HTTP 409 {"error":"Not enough remaining portions (4 left)"}
POST /api/orders {"menuItemId":4,"companyName":"Phase 2 test","deliveryDate":"2026-12-25","quantity":25} -> HTTP 201 {"id":27,"deliveryDate":"2026-12-25","quantity":25,"baseAmount":1000000,"status":"PENDING"}
POST /api/orders [đồng thời] {"menuItemId":4,"companyName":"Concurrent 1","deliveryDate":"2026-12-25","quantity":5} -> HTTP 201 {"id":28,"deliveryDate":"2026-12-25","quantity":5,"baseAmount":200000,"status":"PENDING"}
POST /api/orders [đồng thời] {"menuItemId":4,"companyName":"Concurrent 2","deliveryDate":"2026-12-25","quantity":5} -> HTTP 409 {"error":"Not enough remaining portions (0 left)"}
SELECT SUM(quantity) món 4, 2026-12-25 sau hai request đồng thời -> 30
[Vite 5173] GET /api/health -> HTTP 200 {"ok":true,"today":"2026-12-16"}
[Vite 5173] GET /api/orders?date=2026-12-18&status=PENDING -> HTTP 200 {"ids":[5,7,24]}
Các kiểm tra HTTP/MySQL trên đã đạt.
Playwright qua Vite :5173: lọc theo ngày -> 5,6,7,8,24; kết hợp PENDING -> 5,7,24; bấm Xác nhận đơn #5 -> HTTP 200 CONFIRMED; vẫn giữ bộ lọc, danh sách còn 7,24; tải lại vẫn thấy trạng thái đã xác nhận; đơn quá khứ/đã xác nhận không có nút; Console 0 lỗi.
```
