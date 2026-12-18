# Log kiểm thử thực tế Phase 3 · Mục 4.2

Các phản hồi tạo đơn và cập nhật đơn được rút gọn còn những trường dùng đối chiếu. Các fixture bổ sung chỉ tồn tại trong MySQL thử nghiệm.

- Backend `.\gradlew.bat --offline --no-daemon build test` với JDK 17.0.19 → `BUILD SUCCESSFUL`, `test NO-SOURCE`.
- Frontend `npm run build` → thành công với Vite 5.4.21. `npm run test --if-present` kết thúc thành công vì chưa có test script.
- Ca HTTP 500 dùng trigger tạo lỗi có chủ đích trên MySQL thử nghiệm. Truy vấn ngay sau đó kiểm tra rollback của đơn và lịch sử.

```text
MySQL 8.0.45, 127.0.0.1:33317, datadir tách riêng, init.sql gốc: 6 món, 22 đơn. Trước boot chưa có bảng lịch sử.
GET /api/health -> HTTP 200 {"ok":true,"today":"2026-12-16"}
Sau boot ddl-auto=update: bảng quantity_change_logs có FK meal_orders(id) và index (order_id,id), 0 log.
GET /api/orders/5/history -> HTTP 200 {"history":[]}
GET /api/orders/9/history -> HTTP 200 {"history":[]}
GET /api/orders/11/history -> HTTP 200 {"history":[]}
POST /api/orders/5/quantity {"newQuantity":46} -> HTTP 409 {"error":"Not enough remaining portions (5 left)"}
POST /api/orders/5/quantity {} -> HTTP 400 {"error":"newQuantity must add 1 to 30 whole portions"}
POST /api/orders/5/quantity {"newQuantity":null} -> HTTP 400 {"error":"newQuantity must add 1 to 30 whole portions"}
POST /api/orders/5/quantity {"newQuantity":39} -> HTTP 400 {"error":"newQuantity must add 1 to 30 whole portions"}
POST /api/orders/5/quantity {"newQuantity":40} -> HTTP 400 {"error":"newQuantity must add 1 to 30 whole portions"}
POST /api/orders/5/quantity {"newQuantity":71} -> HTTP 400 {"error":"newQuantity must add 1 to 30 whole portions"}
POST /api/orders/5/quantity {"newQuantity":41.5} -> HTTP 400 {"error":"Invalid JSON payload"}
POST /api/orders/5/quantity {"newQuantity":"41"} -> HTTP 400 {"error":"Invalid JSON payload"}
POST /api/orders/5/quantity {"newQuantity":true} -> HTTP 400 {"error":"Invalid JSON payload"}
SQL đơn #5 sau các request lỗi: quantity, modify_count, base_amount, added_amount, số log = 40	0	1800000	0	0
POST /api/orders/5/quantity {"newQuantity":45} -> HTTP 200 {"order":{"id":5,"status":"PENDING","quantity":45,"unitPrice":45000,"modifyCount":1,"baseAmount":1800000,"addedAmount":225000},"fee":225000,"history":[{"id":1,"oldQuantity":40,"newQuantity":45,"addedQuantity":5,"fee":225000,"changedDate":"2026-12-16"}]}
GET /api/orders/5/history -> HTTP 200 {"history":[{"id":1,"oldQuantity":40,"newQuantity":45,"addedQuantity":5,"fee":225000,"changedDate":"2026-12-16"}]}
SQL SELECT log WHERE order_id=5 -> 5	40	45	5	225000	2026-12-16
POST /api/orders/5/quantity {"newQuantity":46} -> HTTP 409 {"error":"Not enough remaining portions (0 left)"}
POST /api/orders/1/quantity {"newQuantity":31} -> HTTP 409 {"error":"deliveryDate must be after today"}
POST /api/orders/3/quantity {"newQuantity":26} -> HTTP 409 {"error":"Kitchen cutoff has passed"}
POST /api/orders/8/quantity {"newQuantity":13} -> HTTP 409 {"error":"Only pending or confirmed orders can add portions"}
POST /api/orders/9/quantity {"newQuantity":19} -> HTTP 409 {"error":"Order has already added portions twice"}
POST /api/orders/11/quantity {"newQuantity":26} -> HTTP 409 {"error":"Only pending or confirmed orders can add portions"}
GET /api/orders/9/history -> HTTP 200 {"history":[]}
POST /api/orders/999999/quantity {"newQuantity":20} -> HTTP 404 {"error":"Order not found"}
GET /api/orders/999999/history -> HTTP 404 {"error":"Order not found"}
GET /api/orders/abc/history -> HTTP 400 {"error":"Invalid id"}
POST /api/orders {"menuItemId":1,"companyName":"Phase 3 test","deliveryDate":"2026-12-24","quantity":10} -> HTTP 201 {"order":{"id":23,"status":"PENDING","quantity":10,"unitPrice":45000,"modifyCount":0,"baseAmount":450000,"addedAmount":0}}
POST /api/orders/23/quantity {"newQuantity":11} -> HTTP 200 {"order":{"id":23,"status":"PENDING","quantity":11,"unitPrice":45000,"modifyCount":1,"baseAmount":450000,"addedAmount":45000},"fee":45000,"history":[{"id":2,"oldQuantity":10,"newQuantity":11,"addedQuantity":1,"fee":45000,"changedDate":"2026-12-16"}]}
GET /api/orders/23/history -> HTTP 200 {"history":[{"id":2,"oldQuantity":10,"newQuantity":11,"addedQuantity":1,"fee":45000,"changedDate":"2026-12-16"}]}
POST /api/orders/23/quantity {"newQuantity":22} -> HTTP 200 {"order":{"id":23,"status":"PENDING","quantity":22,"unitPrice":45000,"modifyCount":2,"baseAmount":450000,"addedAmount":535500},"fee":490500,"history":[{"id":2,"oldQuantity":10,"newQuantity":11,"addedQuantity":1,"fee":45000,"changedDate":"2026-12-16"},{"id":3,"oldQuantity":11,"newQuantity":22,"addedQuantity":11,"fee":490500,"changedDate":"2026-12-16"}]}
GET /api/orders/23/history -> HTTP 200 {"history":[{"id":2,"oldQuantity":10,"newQuantity":11,"addedQuantity":1,"fee":45000,"changedDate":"2026-12-16"},{"id":3,"oldQuantity":11,"newQuantity":22,"addedQuantity":11,"fee":490500,"changedDate":"2026-12-16"}]}
POST /api/orders/23/quantity {"newQuantity":23} -> HTTP 409 {"error":"Order has already added portions twice"}
POST /api/orders {"menuItemId":1,"companyName":"Phase 3 test","deliveryDate":"2026-12-25","quantity":10} -> HTTP 201 {"order":{"id":24,"status":"PENDING","quantity":10,"unitPrice":45000,"modifyCount":0,"baseAmount":450000,"addedAmount":0}}
POST /api/orders/24/quantity {"newQuantity":20} -> HTTP 200 {"order":{"id":24,"status":"PENDING","quantity":20,"unitPrice":45000,"modifyCount":1,"baseAmount":450000,"addedAmount":450000},"fee":450000,"history":[{"id":4,"oldQuantity":10,"newQuantity":20,"addedQuantity":10,"fee":450000,"changedDate":"2026-12-16"}]}
GET /api/orders/24/history -> HTTP 200 {"history":[{"id":4,"oldQuantity":10,"newQuantity":20,"addedQuantity":10,"fee":450000,"changedDate":"2026-12-16"}]}
POST /api/orders {"menuItemId":1,"companyName":"Phase 3 test","deliveryDate":"2026-12-26","quantity":10} -> HTTP 201 {"order":{"id":25,"status":"PENDING","quantity":10,"unitPrice":45000,"modifyCount":0,"baseAmount":450000,"addedAmount":0}}
POST /api/orders/25/quantity {"newQuantity":21} -> HTTP 200 {"order":{"id":25,"status":"PENDING","quantity":21,"unitPrice":45000,"modifyCount":1,"baseAmount":450000,"addedAmount":490500},"fee":490500,"history":[{"id":5,"oldQuantity":10,"newQuantity":21,"addedQuantity":11,"fee":490500,"changedDate":"2026-12-16"}]}
GET /api/orders/25/history -> HTTP 200 {"history":[{"id":5,"oldQuantity":10,"newQuantity":21,"addedQuantity":11,"fee":490500,"changedDate":"2026-12-16"}]}
POST /api/orders {"menuItemId":1,"companyName":"Phase 3 test","deliveryDate":"2026-12-27","quantity":10} -> HTTP 201 {"order":{"id":26,"status":"PENDING","quantity":10,"unitPrice":45000,"modifyCount":0,"baseAmount":450000,"addedAmount":0}}
Fixture: đổi giá thực đơn món 1 thành 81000 sau khi tạo đơn; đơn giữ unitPrice 45000.
POST /api/orders/26/quantity {"newQuantity":25} -> HTTP 200 {"order":{"id":26,"status":"PENDING","quantity":25,"unitPrice":45000,"modifyCount":1,"baseAmount":450000,"addedAmount":652500},"fee":652500,"history":[{"id":6,"oldQuantity":10,"newQuantity":25,"addedQuantity":15,"fee":652500,"changedDate":"2026-12-16"}]}
GET /api/orders/26/history -> HTTP 200 {"history":[{"id":6,"oldQuantity":10,"newQuantity":25,"addedQuantity":15,"fee":652500,"changedDate":"2026-12-16"}]}
POST /api/orders {"menuItemId":1,"companyName":"Phase 3 test","deliveryDate":"2026-12-28","quantity":10} -> HTTP 201 {"order":{"id":27,"status":"PENDING","quantity":10,"unitPrice":45000,"modifyCount":0,"baseAmount":450000,"addedAmount":0}}
POST /api/orders/27/confirm -> HTTP 200 {"order":{"id":27,"status":"CONFIRMED","quantity":10,"unitPrice":45000,"modifyCount":0,"baseAmount":450000,"addedAmount":0}}
POST /api/orders/27/quantity {"newQuantity":40} -> HTTP 200 {"order":{"id":27,"status":"CONFIRMED","quantity":40,"unitPrice":45000,"modifyCount":1,"baseAmount":450000,"addedAmount":1260000},"fee":1260000,"history":[{"id":7,"oldQuantity":10,"newQuantity":40,"addedQuantity":30,"fee":1260000,"changedDate":"2026-12-16"}]}
GET /api/orders/27/history -> HTTP 200 {"history":[{"id":7,"oldQuantity":10,"newQuantity":40,"addedQuantity":30,"fee":1260000,"changedDate":"2026-12-16"}]}
POST /api/orders {"menuItemId":1,"companyName":"Phase 3 test","deliveryDate":"2026-12-29","quantity":5} -> HTTP 201 {"order":{"id":28,"status":"PENDING","quantity":5,"unitPrice":45005,"modifyCount":0,"baseAmount":225025,"addedAmount":0}}
POST /api/orders/28/quantity {"newQuantity":16} -> HTTP 200 {"order":{"id":28,"status":"PENDING","quantity":16,"unitPrice":45005,"modifyCount":1,"baseAmount":225025,"addedAmount":490555},"fee":490555,"history":[{"id":8,"oldQuantity":5,"newQuantity":16,"addedQuantity":11,"fee":490555,"changedDate":"2026-12-16"}]}
VND lẻ: 10 × 45005 + 0,9 × 45005 = 490554,5, làm tròn 490555.
POST /api/orders {"menuItemId":1,"companyName":"Phase 3 test","deliveryDate":"2026-12-30","quantity":5} -> HTTP 201 {"order":{"id":29,"status":"PENDING","quantity":5,"unitPrice":45000,"modifyCount":0,"baseAmount":225000,"addedAmount":0}}
POST /api/orders/29/quantity {"newQuantity":6} -> HTTP 500 {"timestamp":"2026-12-18T01:22:06.570+00:00","status":500,"error":"Internal Server Error","path":"/api/orders/29/quantity"}
GET /api/orders/29/history -> HTTP 200 {"history":[]}
SQL rollback khi ghi log lỗi: quantity, modify_count, base_amount, added_amount, số log = 5	0	225000	0	0
POST /api/orders {"menuItemId":1,"companyName":"Phase 3 test","deliveryDate":"2026-12-31","quantity":55} -> HTTP 201 {"order":{"id":30,"status":"PENDING","quantity":55,"unitPrice":45000,"modifyCount":0,"baseAmount":2475000,"addedAmount":0}}
POST /api/orders {"menuItemId":1,"companyName":"Phase 3 test","deliveryDate":"2026-12-31","quantity":5} -> HTTP 201 {"order":{"id":31,"status":"PENDING","quantity":5,"unitPrice":45000,"modifyCount":0,"baseAmount":225000,"addedAmount":0}}
POST /api/orders/30/quantity {"newQuantity":60} -> HTTP 409 {"error":"Not enough remaining portions (0 left)"}
SQL sau tạo đơn và tăng suất đồng thời: tổng giữ = 60, chỉ một request thành công.
GET /api/orders/5/history -> HTTP 200 {"history":[{"id":1,"oldQuantity":40,"newQuantity":45,"addedQuantity":5,"fee":225000,"changedDate":"2026-12-16"}]}
Playwright Vite :5173: đơn #9 trả lịch sử rỗng; đơn đến hạn, ngày mai, sai trạng thái hoặc hết lượt không có nút Tăng suất. Đơn #7 tăng lên 21 suất, HTTP 200, lượt 1, phí 48000 VND, addedAmount 48000 VND. Banner và bảng cập nhật, giữ cả hai bộ lọc. Reload rồi GET /api/orders/7/history và đọc bảng -> 2026-12-16 | 20 | 21 | 1 | 48.000 VND; Console 0 lỗi.
SQL xác nhận thao tác trên trình duyệt, đơn #7 -> 20	21	1	48000	2026-12-16
Tất cả kiểm tra API, MySQL và React trên đã đạt.
```
