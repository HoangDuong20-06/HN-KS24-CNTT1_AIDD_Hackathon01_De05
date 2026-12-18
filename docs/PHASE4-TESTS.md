# Log kiểm thử thực tế Phase 4 · Mục 4.3

Phản hồi đơn được rút gọn còn các trường dùng đối chiếu. Các fixture chỉ tồn tại trong MySQL thử nghiệm.

- Backend `.\gradlew.bat --offline --no-daemon build test` với JDK 17.0.19 → `BUILD SUCCESSFUL`, `test NO-SOURCE`.
- Frontend `npm run build` → thành công với Vite 5.4.21. `npm run test --if-present` kết thúc thành công vì chưa có script test.

```text
MySQL 8.0.45, 127.0.0.1:33318, datadir tách riêng, init.sql gốc: 6 món, 22 đơn.
GET /api/health -> HTTP 200 {"today":"2026-12-16","ok":true}
GET /api/reports/daily?date=2026-12-15 -> HTTP 200 {"date":"2026-12-15","deliveredOrderCount":4,"deliveredQuantity":100,"occupancyRate":40,"revenue":5338000}
SQL đối chiếu seed: số đơn, số suất, doanh thu = 4	100	5338000; tổng daily_limit = 250
GET /api/reports/daily?date=2026-12-31 -> HTTP 200 {"date":"2026-12-31","deliveredOrderCount":0,"deliveredQuantity":0,"occupancyRate":0,"revenue":0}
GET /api/reports/daily -> HTTP 400 {"error":"date must be a valid YYYY-MM-DD date"}
GET /api/reports/daily?date= -> HTTP 400 {"error":"date must be a valid YYYY-MM-DD date"}
GET /api/reports/daily?date=2026-13-01 -> HTTP 400 {"error":"date is not a valid calendar date"}
GET /api/reports/daily?date=2026-02-30 -> HTTP 400 {"error":"date is not a valid calendar date"}
GET /api/reports/daily?date=16%2F12%2F2026 -> HTTP 400 {"error":"date must be a valid YYYY-MM-DD date"}
POST /api/orders/1/deliver {"lateMinutes":-1} -> HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
POST /api/orders/1/deliver {"lateMinutes":0.5} -> HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
POST /api/orders/1/deliver {"lateMinutes":"29"} -> HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
POST /api/orders/1/deliver {"lateMinutes":true} -> HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
POST /api/orders/1/deliver {"lateMinutes":null} -> HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
POST /api/orders/1/deliver {"lateMinutes":2147483648} -> HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
POST /api/orders/1/deliver [] -> HTTP 400 {"error":"Invalid JSON payload"}
POST /api/orders/1/deliver null -> HTTP 400 {"error":"Invalid JSON payload"}
POST /api/orders/1/deliver { -> HTTP 400 {"error":"Invalid JSON payload"}
SQL đơn #1 giữ nguyên sau payload lỗi -> CONFIRMED	0	0	0	0	NULL
POST /api/orders/2/deliver {"lateMinutes":0} -> HTTP 409 {"error":"Only confirmed orders can be delivered"}
POST /api/orders/3/deliver {"lateMinutes":0} -> HTTP 409 {"error":"deliveryDate must be today"}
POST /api/orders/11/deliver {"lateMinutes":0} -> HTTP 409 {"error":"Only confirmed orders can be delivered"}
POST /api/orders/19/deliver {"lateMinutes":0} -> HTTP 409 {"error":"Only confirmed orders can be delivered"}
Fixture #23: date=2026-12-14, quantity=10, base=450000, added=0, status=CONFIRMED, deliveredDate=null, totalAmount=0.
POST /api/orders/23/deliver {"lateMinutes":0} -> HTTP 409 {"error":"deliveryDate must be today"}
POST /api/orders/999999/deliver {} -> HTTP 404 {"error":"Order not found"}
POST /api/orders/abc/deliver {} -> HTTP 400 {"error":"Invalid id"}
POST /api/orders/1/deliver -> HTTP 200 {"order":{"id":1,"status":"DELIVERED","deliveryDate":"2026-12-16","deliveredDate":"2026-12-16","lateMinutes":0,"baseAmount":1350000,"addedAmount":0,"serviceFee":68000,"vatAmount":113000,"totalAmount":1531000}}
SQL đơn #1: status, late_minutes, service_fee, vat_amount, total_amount, delivered_date -> DELIVERED	0	68000	113000	1531000	2026-12-16
POST /api/orders/1/deliver {} -> HTTP 409 {"error":"Only confirmed orders can be delivered"}
POST /api/orders/1/confirm -> HTTP 409 {"error":"Only pending orders can be confirmed"}
POST /api/orders/1/quantity {"newQuantity":31} -> HTTP 409 {"error":"Only pending or confirmed orders can add portions"}
Fixture #24: date=2026-12-16, quantity=10, base=1000000, added=224000, status=CONFIRMED, deliveredDate=null, totalAmount=0.
POST /api/orders/24/deliver {} -> HTTP 200 {"order":{"id":24,"status":"DELIVERED","deliveryDate":"2026-12-16","deliveredDate":"2026-12-16","lateMinutes":0,"baseAmount":1000000,"addedAmount":224000,"serviceFee":62000,"vatAmount":103000,"totalAmount":1389000}}
Fixture #25: date=2026-12-16, quantity=10, base=3200000, added=0, status=CONFIRMED, deliveredDate=null, totalAmount=0.
POST /api/orders/25/deliver {"lateMinutes":0} -> HTTP 200 {"order":{"id":25,"status":"DELIVERED","deliveryDate":"2026-12-16","deliveredDate":"2026-12-16","lateMinutes":0,"baseAmount":3200000,"addedAmount":0,"serviceFee":150000,"vatAmount":268000,"totalAmount":3618000}}
Fixture #26: date=2026-12-16, quantity=10, base=1350000, added=0, status=CONFIRMED, deliveredDate=null, totalAmount=0.
POST /api/orders/26/deliver {"lateMinutes":29} -> HTTP 200 {"order":{"id":26,"status":"DELIVERED","deliveryDate":"2026-12-16","deliveredDate":"2026-12-16","lateMinutes":29,"baseAmount":1350000,"addedAmount":0,"serviceFee":68000,"vatAmount":113000,"totalAmount":1531000}}
Fixture #27: date=2026-12-16, quantity=10, base=1350000, added=0, status=CONFIRMED, deliveredDate=null, totalAmount=0.
POST /api/orders/27/deliver {"lateMinutes":30} -> HTTP 200 {"order":{"id":27,"status":"DELIVERED","deliveryDate":"2026-12-16","deliveredDate":"2026-12-16","lateMinutes":30,"baseAmount":1350000,"addedAmount":0,"serviceFee":0,"vatAmount":108000,"totalAmount":1458000}}
Fixture #28: date=2026-12-16, quantity=10, base=106250, added=0, status=CONFIRMED, deliveredDate=null, totalAmount=0.
POST /api/orders/28/deliver {"lateMinutes":30} -> HTTP 200 {"order":{"id":28,"status":"DELIVERED","deliveryDate":"2026-12-16","deliveredDate":"2026-12-16","lateMinutes":30,"baseAmount":106250,"addedAmount":0,"serviceFee":0,"vatAmount":9000,"totalAmount":115250}}
Fixture #29: date=2026-12-16, quantity=10, base=2000000000, added=1000000000, status=CONFIRMED, deliveredDate=null, totalAmount=0.
POST /api/orders/29/deliver {"lateMinutes":0} -> HTTP 400 {"error":"totalAmount is outside the supported range"}
Fixture #30: date=2026-12-16, quantity=10, base=450000, added=0, status=CONFIRMED, deliveredDate=null, totalAmount=0.
POST /api/orders/30/deliver {"lateMinutes":0} -> HTTP 200 {"order":{"id":30,"status":"DELIVERED","deliveryDate":"2026-12-16","deliveredDate":"2026-12-16","lateMinutes":0,"baseAmount":450000,"addedAmount":0,"serviceFee":23000,"vatAmount":38000,"totalAmount":511000}}
POST /api/orders/30/deliver {"lateMinutes":0} -> HTTP 409 {"error":"Only confirmed orders can be delivered"}
SQL sau hai request giao đồng thời: chỉ một thành công, số tiền và trạng thái lưu đúng.
POST /api/orders/3/quantity {"newQuantity":26} -> HTTP 409 {"error":"Kitchen cutoff has passed"}
POST /api/orders/7/quantity {"newQuantity":21} -> HTTP 200 {"order":{"id":7,"status":"PENDING","deliveryDate":"2026-12-18","deliveredDate":null,"lateMinutes":0,"baseAmount":960000,"addedAmount":48000,"serviceFee":0,"vatAmount":0,"totalAmount":0}}
Fixture #31: date=2026-12-10, quantity=90, base=900000, added=0, status=DELIVERED, deliveredDate=2026-12-11, totalAmount=990000.
Fixture báo cáo: tổng công suất 240, đơn 90 suất có ngày giao 10/12 và ngày giao thực tế 11/12.
GET /api/reports/daily?date=2026-12-10 -> HTTP 200 {"date":"2026-12-10","deliveredOrderCount":1,"deliveredQuantity":90,"occupancyRate":38,"revenue":990000}
GET /api/reports/daily?date=2026-12-11 -> HTTP 200 {"date":"2026-12-11","deliveredOrderCount":0,"deliveredQuantity":0,"occupancyRate":0,"revenue":0}
GET /api/reports/daily?date=2026-12-15 -> HTTP 200 {"date":"2026-12-15","deliveredOrderCount":4,"deliveredQuantity":100,"occupancyRate":0,"revenue":5338000}
[Vite] GET /api/reports/daily?date=2026-12-15 -> HTTP 200 {"date":"2026-12-15","deliveredOrderCount":4,"deliveredQuantity":100,"occupancyRate":40,"revenue":5338000}
Playwright qua Vite :5173: báo cáo 15/12 hiển thị 4 | 100 | 40% | 5.338.000 VND trong lúc bảng đơn lọc 16/12. Giao #20 trễ 30 phút -> HTTP 200, chi tiết tiền 1.100.000 VND | 0 VND | 0 VND | 88.000 VND | 1.188.000 VND. Báo cáo TODAY tự cập nhật từ {"date":"2026-12-16","deliveredOrderCount":7,"deliveredQuantity":90,"occupancyRate":36,"revenue":10153250} thành {"date":"2026-12-16","deliveredOrderCount":8,"deliveredQuantity":110,"occupancyRate":44,"revenue":11341250}. Giữ bộ lọc, reload vẫn thấy đơn đã giao; Console 0 lỗi.
SQL đối chiếu đơn #20 từ trình duyệt -> DELIVERED	30	0	88000	1188000	2026-12-16
GET /api/reports/daily?date=2026-12-16 -> HTTP 200 {"date":"2026-12-16","deliveredOrderCount":8,"deliveredQuantity":110,"occupancyRate":44,"revenue":11341250}
SQL đối chiếu báo cáo TODAY sau thao tác trên trình duyệt -> 8, 110, 11341250
Tất cả kiểm tra API, MySQL và React trên đã đạt.
```
