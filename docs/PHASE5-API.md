# Phase 5 - API and SQL evidence

```text
Target http://127.0.0.1:8080/, UTC 2026-12-18T01:41:20.0593446Z
REQUEST GET /api/health
HTTP 200 {"today":"2026-12-16","ok":true}
REQUEST GET /api/menu-items
HTTP 200 {"menuItems":[{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},{"id":3,"name":"Bun bo Hue","unitPrice":55000,"dailyLimit":40},{"id":4,"name":"Com chay thap cam","unitPrice":40000,"dailyLimit":30},{"id":5,"name":"Mi Quang tom thit","unitPrice":48000,"dailyLimit":40},{"id":6,"name":"Com ca kho to","unitPrice":52000,"dailyLimit":30}]}
REQUEST GET /api/orders
HTTP 200 {"orders":[{"id":1,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty An Phat","deliveryDate":"2026-12-16","quantity":30,"unitPrice":45000,"baseAmount":1350000,"status":"CONFIRMED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":2,"menuItem":{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},"companyName":"Cong ty Minh Long","deliveryDate":"2026-12-16","quantity":20,"unitPrice":50000,"baseAmount":1000000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":3,"menuItem":{"id":3,"name":"Bun bo Hue","unitPrice":55000,"dailyLimit":40},"companyName":"Cong ty Sao Viet","deliveryDate":"2026-12-17","quantity":25,"unitPrice":55000,"baseAmount":1375000,"status":"CONFIRMED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":4,"menuItem":{"id":4,"name":"Com chay thap cam","unitPrice":40000,"dailyLimit":30},"companyName":"Cong ty Hoa Binh","deliveryDate":"2026-12-19","quantity":25,"unitPrice":40000,"baseAmount":1000000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":5,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Tan Tien","deliveryDate":"2026-12-18","quantity":40,"unitPrice":45000,"baseAmount":1800000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":6,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Dai Duong","deliveryDate":"2026-12-18","quantity":15,"unitPrice":45000,"baseAmount":675000,"status":"CONFIRMED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":7,"menuItem":{"id":5,"name":"Mi Quang tom thit","unitPrice":48000,"dailyLimit":40},"companyName":"Cong ty Nam Son","deliveryDate":"2026-12-18","quantity":20,"unitPrice":48000,"baseAmount":960000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":8,"menuItem":{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},"companyName":"Cong ty Bac Ha","deliveryDate":"2026-12-18","quantity":12,"unitPrice":50000,"baseAmount":600000,"status":"CANCELLED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":9,"menuItem":{"id":6,"name":"Com ca kho to","unitPrice":52000,"dailyLimit":30},"companyName":"Cong ty Kim Long","deliveryDate":"2026-12-20","quantity":18,"unitPrice":52000,"baseAmount":520000,"status":"PENDING","modifyCount":2,"addedAmount":416000,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":10,"menuItem":{"id":3,"name":"Bun bo Hue","unitPrice":55000,"dailyLimit":40},"companyName":"Cong ty Thanh Cong","deliveryDate":"2026-12-21","quantity":20,"unitPrice":55000,"baseAmount":1100000,"status":"CONFIRMED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":11,"menuItem":{"id":5,"name":"Mi Quang tom thit","unitPrice":48000,"dailyLimit":40},"companyName":"Cong ty Viet Tin","deliveryDate":"2026-12-14","quantity":25,"unitPrice":48000,"baseAmount":1200000,"status":"DELIVERED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":60000,"vatAmount":101000,"totalAmount":1361000,"deliveredDate":"2026-12-14"},{"id":12,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Hai Au","deliveryDate":"2026-12-15","quantity":35,"unitPrice":45000,"baseAmount":1575000,"status":"DELIVERED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":79000,"vatAmount":132000,"totalAmount":1786000,"deliveredDate":"2026-12-15"},{"id":13,"menuItem":{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},"companyName":"Cong ty Phu Gia","deliveryDate":"2026-12-15","quantity":28,"unitPrice":50000,"baseAmount":1400000,"status":"DELIVERED","modifyCount":0,"addedAmount":0,"lateMinutes":40,"serviceFee":0,"vatAmount":112000,"totalAmount":1512000,"deliveredDate":"2026-12-15"},{"id":14,"menuItem":{"id":3,"name":"Bun bo Hue","unitPrice":55000,"dailyLimit":40},"companyName":"Cong ty Long Hai","deliveryDate":"2026-12-15","quantity":22,"unitPrice":55000,"baseAmount":550000,"status":"DELIVERED","modifyCount":1,"addedAmount":649000,"lateMinutes":10,"serviceFee":60000,"vatAmount":101000,"totalAmount":1360000,"deliveredDate":"2026-12-15"},{"id":15,"menuItem":{"id":6,"name":"Com ca kho to","unitPrice":52000,"dailyLimit":30},"companyName":"Cong ty Song Hong","deliveryDate":"2026-12-15","quantity":10,"unitPrice":52000,"baseAmount":520000,"status":"CANCELLED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":16,"menuItem":{"id":4,"name":"Com chay thap cam","unitPrice":40000,"dailyLimit":30},"companyName":"Cong ty Binh Minh","deliveryDate":"2026-12-15","quantity":15,"unitPrice":40000,"baseAmount":600000,"status":"DELIVERED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":30000,"vatAmount":50000,"totalAmount":680000,"deliveredDate":"2026-12-15"},{"id":17,"menuItem":{"id":5,"name":"Mi Quang tom thit","unitPrice":48000,"dailyLimit":40},"companyName":"Cong ty Quang Trung","deliveryDate":"2026-12-22","quantity":30,"unitPrice":48000,"baseAmount":1440000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":18,"menuItem":{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},"companyName":"Cong ty Thai Son","deliveryDate":"2026-12-19","quantity":45,"unitPrice":50000,"baseAmount":2250000,"status":"CONFIRMED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":19,"menuItem":{"id":6,"name":"Com ca kho to","unitPrice":52000,"dailyLimit":30},"companyName":"Cong ty Gia Huy","deliveryDate":"2026-12-16","quantity":12,"unitPrice":52000,"baseAmount":624000,"status":"CANCELLED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":20,"menuItem":{"id":3,"name":"Bun bo Hue","unitPrice":55000,"dailyLimit":40},"companyName":"Cong ty Duc Thanh","deliveryDate":"2026-12-16","quantity":20,"unitPrice":55000,"baseAmount":1100000,"status":"CONFIRMED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":21,"menuItem":{"id":4,"name":"Com chay thap cam","unitPrice":40000,"dailyLimit":30},"companyName":"Cong ty Hong Phat","deliveryDate":"2026-12-23","quantity":10,"unitPrice":40000,"baseAmount":400000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":22,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Vinh Phat","deliveryDate":"2026-12-13","quantity":30,"unitPrice":45000,"baseAmount":1350000,"status":"DELIVERED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":68000,"vatAmount":113000,"totalAmount":1531000,"deliveredDate":"2026-12-13"}]}
REQUEST GET /api/reports/daily?date=2026-12-15
HTTP 200 {"date":"2026-12-15","deliveredOrderCount":4,"deliveredQuantity":100,"occupancyRate":40,"revenue":5338000}
SQL SELECT @@port, @@datadir
33319	C:\Users\admin\Downloads\AIDD_Hackathon01_Exam05_starter-kit\starter-kit\cateringbox-order\backend\.gradle\phase5-mysql-data\
SQL SELECT COUNT(*) FROM quantity_change_logs
0
4.1 create, filter and confirm
REQUEST GET /api/orders?date=2026-12-18
HTTP 200 {"orders":[{"id":5,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Tan Tien","deliveryDate":"2026-12-18","quantity":40,"unitPrice":45000,"baseAmount":1800000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":6,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Dai Duong","deliveryDate":"2026-12-18","quantity":15,"unitPrice":45000,"baseAmount":675000,"status":"CONFIRMED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":7,"menuItem":{"id":5,"name":"Mi Quang tom thit","unitPrice":48000,"dailyLimit":40},"companyName":"Cong ty Nam Son","deliveryDate":"2026-12-18","quantity":20,"unitPrice":48000,"baseAmount":960000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":8,"menuItem":{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},"companyName":"Cong ty Bac Ha","deliveryDate":"2026-12-18","quantity":12,"unitPrice":50000,"baseAmount":600000,"status":"CANCELLED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}]}
REQUEST GET /api/orders?date=2026-12-18&status=PENDING
HTTP 200 {"orders":[{"id":5,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Tan Tien","deliveryDate":"2026-12-18","quantity":40,"unitPrice":45000,"baseAmount":1800000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":7,"menuItem":{"id":5,"name":"Mi Quang tom thit","unitPrice":48000,"dailyLimit":40},"companyName":"Cong ty Nam Son","deliveryDate":"2026-12-18","quantity":20,"unitPrice":48000,"baseAmount":960000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}]}
REQUEST GET /api/orders?status=PENDING
HTTP 200 {"orders":[{"id":2,"menuItem":{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},"companyName":"Cong ty Minh Long","deliveryDate":"2026-12-16","quantity":20,"unitPrice":50000,"baseAmount":1000000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":4,"menuItem":{"id":4,"name":"Com chay thap cam","unitPrice":40000,"dailyLimit":30},"companyName":"Cong ty Hoa Binh","deliveryDate":"2026-12-19","quantity":25,"unitPrice":40000,"baseAmount":1000000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":5,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Tan Tien","deliveryDate":"2026-12-18","quantity":40,"unitPrice":45000,"baseAmount":1800000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":7,"menuItem":{"id":5,"name":"Mi Quang tom thit","unitPrice":48000,"dailyLimit":40},"companyName":"Cong ty Nam Son","deliveryDate":"2026-12-18","quantity":20,"unitPrice":48000,"baseAmount":960000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":9,"menuItem":{"id":6,"name":"Com ca kho to","unitPrice":52000,"dailyLimit":30},"companyName":"Cong ty Kim Long","deliveryDate":"2026-12-20","quantity":18,"unitPrice":52000,"baseAmount":520000,"status":"PENDING","modifyCount":2,"addedAmount":416000,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":17,"menuItem":{"id":5,"name":"Mi Quang tom thit","unitPrice":48000,"dailyLimit":40},"companyName":"Cong ty Quang Trung","deliveryDate":"2026-12-22","quantity":30,"unitPrice":48000,"baseAmount":1440000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":21,"menuItem":{"id":4,"name":"Com chay thap cam","unitPrice":40000,"dailyLimit":30},"companyName":"Cong ty Hong Phat","deliveryDate":"2026-12-23","quantity":10,"unitPrice":40000,"baseAmount":400000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}]}
REQUEST GET /api/orders?date=2026-13-01
HTTP 400 {"error":"date is not a valid calendar date"}
REQUEST GET /api/orders?status=UNKNOWN
HTTP 400 {"error":"Invalid status filter"}
REQUEST POST /api/orders {"quantity":4,"menuItemId":4,"deliveryDate":"2026-12-19","companyName":"Phase 5 API QA"}
HTTP 400 {"error":"quantity must be a whole number >= 5"}
REQUEST POST /api/orders {"quantity":5.5,"menuItemId":4,"deliveryDate":"2026-12-19","companyName":"Phase 5 API QA"}
HTTP 400 {"error":"Invalid JSON payload"}
REQUEST POST /api/orders {"quantity":"5","menuItemId":4,"deliveryDate":"2026-12-19","companyName":"Phase 5 API QA"}
HTTP 400 {"error":"Invalid JSON payload"}
REQUEST POST /api/orders {"quantity":5,"menuItemId":4,"deliveryDate":"2026-12-16","companyName":"Phase 5 API QA"}
HTTP 400 {"error":"deliveryDate must be after today"}
REQUEST POST /api/orders {"quantity":5,"menuItemId":999999,"deliveryDate":"2026-12-19","companyName":"Phase 5 API QA"}
HTTP 404 {"error":"Menu item not found"}
REQUEST POST /api/orders {"quantity":10,"menuItemId":4,"deliveryDate":"2026-12-19","companyName":"Phase 5 API QA"}
HTTP 409 {"error":"Not enough remaining portions (5 left)"}
REQUEST POST /api/orders {"quantity":5,"menuItemId":4,"deliveryDate":"2026-12-19","companyName":"Phase 5 API QA"}
HTTP 201 {"order":{"id":23,"menuItem":{"id":4,"name":"Com chay thap cam","unitPrice":40000,"dailyLimit":30},"companyName":"Phase 5 API QA","deliveryDate":"2026-12-19","quantity":5,"unitPrice":40000,"baseAmount":200000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}}
REQUEST POST /api/orders/23/confirm
HTTP 200 {"order":{"id":23,"menuItem":{"id":4,"name":"Com chay thap cam","unitPrice":40000,"dailyLimit":30},"companyName":"Phase 5 API QA","deliveryDate":"2026-12-19","quantity":5,"unitPrice":40000,"baseAmount":200000,"status":"CONFIRMED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}}
REQUEST POST /api/orders/2/confirm
HTTP 200 {"order":{"id":2,"menuItem":{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},"companyName":"Cong ty Minh Long","deliveryDate":"2026-12-16","quantity":20,"unitPrice":50000,"baseAmount":1000000,"status":"CONFIRMED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}}
REQUEST POST /api/orders/2/confirm
HTTP 409 {"error":"Only pending orders can be confirmed"}
REQUEST POST /api/orders/999999/confirm
HTTP 404 {"error":"Order not found"}
REQUEST POST /api/orders/abc/confirm
HTTP 400 {"error":"Invalid id"}
SQL INSERT INTO meal_orders (menu_item_id,company_name,delivery_date,quantity,unit_price,base_amount,added_amount,status) VALUES (1,'QA fixture','2026-12-14',10,45000,450000,0,'PENDING'); SELECT LAST_INSERT_ID()
24
REQUEST POST /api/orders/24/confirm
HTTP 409 {"error":"deliveryDate is before today"}
SQL SELECT status FROM meal_orders WHERE id=24
PENDING
SQL INSERT INTO menu_items(name,unit_price,daily_limit) VALUES ('QA other menu',73005,70); SELECT LAST_INSERT_ID()
7
SQL INSERT INTO meal_orders(menu_item_id,company_name,delivery_date,quantity,unit_price,base_amount,status) VALUES (7,'QA pending','2027-01-15',20,73005,1460100,'PENDING'),(7,'QA confirmed','2027-01-15',15,73005,1095075,'CONFIRMED'),(7,'QA delivered','2027-01-15',25,73005,1825125,'DELIVERED'),(7,'QA cancelled','2027-01-15',50,73005,3650250,'CANCELLED')
SQL SELECT status,SUM(quantity) FROM meal_orders WHERE menu_item_id=7 AND delivery_date='2027-01-15' GROUP BY status ORDER BY status
CANCELLED	50
CONFIRMED	15
DELIVERED	25
PENDING	20
REQUEST POST /api/orders {"quantity":11,"menuItemId":7,"deliveryDate":"2027-01-15","companyName":"Phase 5 API QA"}
HTTP 409 {"error":"Not enough remaining portions (10 left)"}
REQUEST POST /api/orders {"quantity":10,"menuItemId":7,"deliveryDate":"2027-01-15","companyName":"Phase 5 API QA"}
HTTP 201 {"order":{"id":29,"menuItem":{"id":7,"name":"QA other menu","unitPrice":73005,"dailyLimit":70},"companyName":"Phase 5 API QA","deliveryDate":"2027-01-15","quantity":10,"unitPrice":73005,"baseAmount":730050,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}}
4.2 increase, cutoff and history
REQUEST POST /api/orders/5/quantity {"newQuantity":46}
HTTP 409 {"error":"Not enough remaining portions (5 left)"}
REQUEST POST /api/orders/5/quantity {}
HTTP 400 {"error":"newQuantity must add 1 to 30 whole portions"}
REQUEST POST /api/orders/5/quantity {"newQuantity":null}
HTTP 400 {"error":"newQuantity must add 1 to 30 whole portions"}
REQUEST POST /api/orders/5/quantity {"newQuantity":39}
HTTP 400 {"error":"newQuantity must add 1 to 30 whole portions"}
REQUEST POST /api/orders/5/quantity {"newQuantity":40}
HTTP 400 {"error":"newQuantity must add 1 to 30 whole portions"}
REQUEST POST /api/orders/5/quantity {"newQuantity":71}
HTTP 400 {"error":"newQuantity must add 1 to 30 whole portions"}
REQUEST POST /api/orders/5/quantity {"newQuantity":41.0}
HTTP 400 {"error":"Invalid JSON payload"}
REQUEST POST /api/orders/5/quantity {"newQuantity":41.5}
HTTP 400 {"error":"Invalid JSON payload"}
REQUEST POST /api/orders/5/quantity {"newQuantity":"41"}
HTTP 400 {"error":"Invalid JSON payload"}
REQUEST GET /api/orders/5/history
HTTP 200 {"history":[]}
REQUEST GET /api/orders?date=2026-12-18
HTTP 200 {"orders":[{"id":5,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Tan Tien","deliveryDate":"2026-12-18","quantity":40,"unitPrice":45000,"baseAmount":1800000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":6,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Dai Duong","deliveryDate":"2026-12-18","quantity":15,"unitPrice":45000,"baseAmount":675000,"status":"CONFIRMED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":7,"menuItem":{"id":5,"name":"Mi Quang tom thit","unitPrice":48000,"dailyLimit":40},"companyName":"Cong ty Nam Son","deliveryDate":"2026-12-18","quantity":20,"unitPrice":48000,"baseAmount":960000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},{"id":8,"menuItem":{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},"companyName":"Cong ty Bac Ha","deliveryDate":"2026-12-18","quantity":12,"unitPrice":50000,"baseAmount":600000,"status":"CANCELLED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}]}
REQUEST POST /api/orders/5/quantity {"newQuantity":45}
HTTP 200 {"order":{"id":5,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty Tan Tien","deliveryDate":"2026-12-18","quantity":45,"unitPrice":45000,"baseAmount":1800000,"status":"PENDING","modifyCount":1,"addedAmount":225000,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},"fee":225000,"history":[{"id":1,"oldQuantity":40,"newQuantity":45,"addedQuantity":5,"fee":225000,"changedDate":"2026-12-16"}]}
REQUEST GET /api/orders/5/history
HTTP 200 {"history":[{"id":1,"oldQuantity":40,"newQuantity":45,"addedQuantity":5,"fee":225000,"changedDate":"2026-12-16"}]}
REQUEST GET /api/menu-items
HTTP 200 {"menuItems":[{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},{"id":3,"name":"Bun bo Hue","unitPrice":55000,"dailyLimit":40},{"id":4,"name":"Com chay thap cam","unitPrice":40000,"dailyLimit":30},{"id":5,"name":"Mi Quang tom thit","unitPrice":48000,"dailyLimit":40},{"id":6,"name":"Com ca kho to","unitPrice":52000,"dailyLimit":30},{"id":7,"name":"QA other menu","unitPrice":73005,"dailyLimit":70}]}
REQUEST POST /api/orders/5/quantity {"newQuantity":46}
HTTP 409 {"error":"Not enough remaining portions (0 left)"}
REQUEST POST /api/orders/1/quantity {"newQuantity":31}
HTTP 409 {"error":"deliveryDate must be after today"}
REQUEST POST /api/orders/3/quantity {"newQuantity":26}
HTTP 409 {"error":"Kitchen cutoff has passed"}
REQUEST POST /api/orders/8/quantity {"newQuantity":13}
HTTP 409 {"error":"Only pending or confirmed orders can add portions"}
REQUEST POST /api/orders/11/quantity {"newQuantity":26}
HTTP 409 {"error":"Only pending or confirmed orders can add portions"}
REQUEST POST /api/orders/9/quantity {"newQuantity":19}
HTTP 409 {"error":"Order has already added portions twice"}
REQUEST GET /api/orders/9/history
HTTP 200 {"history":[]}
REQUEST POST /api/orders/999999/quantity {"newQuantity":20}
HTTP 404 {"error":"Order not found"}
REQUEST GET /api/orders/999999/history
HTTP 404 {"error":"Order not found"}
REQUEST POST /api/orders {"quantity":5,"menuItemId":1,"deliveryDate":"2026-12-25","companyName":"Phase 5 API QA"}
HTTP 201 {"order":{"id":30,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Phase 5 API QA","deliveryDate":"2026-12-25","quantity":5,"unitPrice":45000,"baseAmount":225000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}}
REQUEST POST /api/orders/30/quantity {"newQuantity":15}
HTTP 200 {"order":{"id":30,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Phase 5 API QA","deliveryDate":"2026-12-25","quantity":15,"unitPrice":45000,"baseAmount":225000,"status":"PENDING","modifyCount":1,"addedAmount":450000,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},"fee":450000,"history":[{"id":2,"oldQuantity":5,"newQuantity":15,"addedQuantity":10,"fee":450000,"changedDate":"2026-12-16"}]}
REQUEST POST /api/orders/30/quantity {"newQuantity":30}
HTTP 200 {"order":{"id":30,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Phase 5 API QA","deliveryDate":"2026-12-25","quantity":30,"unitPrice":45000,"baseAmount":225000,"status":"PENDING","modifyCount":2,"addedAmount":1102500,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},"fee":652500,"history":[{"id":2,"oldQuantity":5,"newQuantity":15,"addedQuantity":10,"fee":450000,"changedDate":"2026-12-16"},{"id":3,"oldQuantity":15,"newQuantity":30,"addedQuantity":15,"fee":652500,"changedDate":"2026-12-16"}]}
REQUEST POST /api/orders/30/quantity {"newQuantity":31}
HTTP 409 {"error":"Order has already added portions twice"}
REQUEST POST /api/orders {"quantity":5,"menuItemId":1,"deliveryDate":"2026-12-26","companyName":"Phase 5 API QA"}
HTTP 201 {"order":{"id":31,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Phase 5 API QA","deliveryDate":"2026-12-26","quantity":5,"unitPrice":45000,"baseAmount":225000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}}
REQUEST POST /api/orders/31/quantity {"newQuantity":16}
HTTP 200 {"order":{"id":31,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Phase 5 API QA","deliveryDate":"2026-12-26","quantity":16,"unitPrice":45000,"baseAmount":225000,"status":"PENDING","modifyCount":1,"addedAmount":490500,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},"fee":490500,"history":[{"id":4,"oldQuantity":5,"newQuantity":16,"addedQuantity":11,"fee":490500,"changedDate":"2026-12-16"}]}
REQUEST POST /api/orders {"quantity":5,"menuItemId":1,"deliveryDate":"2026-12-27","companyName":"Phase 5 API QA"}
HTTP 201 {"order":{"id":32,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Phase 5 API QA","deliveryDate":"2026-12-27","quantity":5,"unitPrice":45000,"baseAmount":225000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}}
REQUEST POST /api/orders/32/quantity {"newQuantity":35}
HTTP 200 {"order":{"id":32,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Phase 5 API QA","deliveryDate":"2026-12-27","quantity":35,"unitPrice":45000,"baseAmount":225000,"status":"PENDING","modifyCount":1,"addedAmount":1260000,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null},"fee":1260000,"history":[{"id":5,"oldQuantity":5,"newQuantity":35,"addedQuantity":30,"fee":1260000,"changedDate":"2026-12-16"}]}
SQL SELECT quantity,modify_count,base_amount,added_amount FROM meal_orders WHERE id=5
45	1	1800000	225000
SQL SELECT order_id,old_quantity,new_quantity,added_quantity,fee,changed_date FROM quantity_change_logs WHERE order_id=5 ORDER BY id
5	40	45	5	225000	2026-12-16
REQUEST POST /api/orders {"quantity":5,"menuItemId":1,"deliveryDate":"2027-01-17","companyName":"Phase 5 API QA"}
HTTP 201 {"order":{"id":33,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Phase 5 API QA","deliveryDate":"2027-01-17","quantity":5,"unitPrice":45000,"baseAmount":225000,"status":"PENDING","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":0,"vatAmount":0,"totalAmount":0,"deliveredDate":null}}
SQL SELECT quantity,modify_count,base_amount,added_amount FROM meal_orders WHERE id=33
5	0	225000	0
SQL CREATE TRIGGER qa_reject_log BEFORE INSERT ON quantity_change_logs FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='QA rollback'
REQUEST POST /api/orders/33/quantity {"newQuantity":6}
HTTP 500 {"timestamp":"2026-12-18T01:41:21.582+00:00","status":500,"error":"Internal Server Error","path":"/api/orders/33/quantity"}
SQL DROP TRIGGER qa_reject_log
SQL SELECT quantity,modify_count,base_amount,added_amount FROM meal_orders WHERE id=33
5	0	225000	0
SQL SELECT COUNT(*) FROM quantity_change_logs WHERE order_id=33
0
4.3 deliver, rounding and reporting
REQUEST GET /api/reports/daily?date=2026-12-15
HTTP 200 {"date":"2026-12-15","deliveredOrderCount":4,"deliveredQuantity":100,"occupancyRate":31,"revenue":5338000}
REQUEST GET /api/reports/daily?date=2026-12-31
HTTP 200 {"date":"2026-12-31","deliveredOrderCount":0,"deliveredQuantity":0,"occupancyRate":0,"revenue":0}
REQUEST GET /api/reports/daily
HTTP 400 {"error":"date must be a valid YYYY-MM-DD date"}
REQUEST GET /api/reports/daily?date=2026-02-30
HTTP 400 {"error":"date is not a valid calendar date"}
REQUEST POST /api/orders/1/deliver {"lateMinutes":-1}
HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
REQUEST POST /api/orders/1/deliver {"lateMinutes":29.0}
HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
REQUEST POST /api/orders/1/deliver {"lateMinutes":29.5}
HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
REQUEST POST /api/orders/1/deliver {"lateMinutes":"29"}
HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
REQUEST POST /api/orders/1/deliver {"lateMinutes":null}
HTTP 400 {"error":"lateMinutes must be a whole number >= 0"}
REQUEST POST /api/orders/1/deliver null
HTTP 400 {"error":"Invalid JSON payload"}
REQUEST POST /api/orders/3/deliver {"lateMinutes":0}
HTTP 409 {"error":"deliveryDate must be today"}
REQUEST POST /api/orders/17/deliver {"lateMinutes":0}
HTTP 409 {"error":"Only confirmed orders can be delivered"}
REQUEST POST /api/orders/999999/deliver
HTTP 404 {"error":"Order not found"}
REQUEST POST /api/orders/1/deliver
HTTP 200 {"order":{"id":1,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"Cong ty An Phat","deliveryDate":"2026-12-16","quantity":30,"unitPrice":45000,"baseAmount":1350000,"status":"DELIVERED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":68000,"vatAmount":113000,"totalAmount":1531000,"deliveredDate":"2026-12-16"}}
REQUEST POST /api/orders/1/confirm
HTTP 409 {"error":"Only pending orders can be confirmed"}
REQUEST POST /api/orders/1/deliver
HTTP 409 {"error":"Only confirmed orders can be delivered"}
REQUEST POST /api/orders/1/quantity {"newQuantity":31}
HTTP 409 {"error":"Only pending or confirmed orders can add portions"}
REQUEST POST /api/orders/2/deliver {"lateMinutes":29}
HTTP 200 {"order":{"id":2,"menuItem":{"id":2,"name":"Com suon nuong","unitPrice":50000,"dailyLimit":50},"companyName":"Cong ty Minh Long","deliveryDate":"2026-12-16","quantity":20,"unitPrice":50000,"baseAmount":1000000,"status":"DELIVERED","modifyCount":0,"addedAmount":0,"lateMinutes":29,"serviceFee":50000,"vatAmount":84000,"totalAmount":1134000,"deliveredDate":"2026-12-16"}}
SQL INSERT INTO meal_orders (menu_item_id,company_name,delivery_date,quantity,unit_price,base_amount,added_amount,status) VALUES (1,'QA fixture','2026-12-16',10,45000,1350000,0,'CONFIRMED'); SELECT LAST_INSERT_ID()
34
REQUEST POST /api/orders/34/deliver {"lateMinutes":30}
HTTP 200 {"order":{"id":34,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"QA fixture","deliveryDate":"2026-12-16","quantity":10,"unitPrice":45000,"baseAmount":1350000,"status":"DELIVERED","modifyCount":0,"addedAmount":0,"lateMinutes":30,"serviceFee":0,"vatAmount":108000,"totalAmount":1458000,"deliveredDate":"2026-12-16"}}
SQL INSERT INTO meal_orders (menu_item_id,company_name,delivery_date,quantity,unit_price,base_amount,added_amount,status) VALUES (1,'QA fixture','2026-12-16',10,45000,1000000,224000,'CONFIRMED'); SELECT LAST_INSERT_ID()
35
REQUEST POST /api/orders/35/deliver {}
HTTP 200 {"order":{"id":35,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"QA fixture","deliveryDate":"2026-12-16","quantity":10,"unitPrice":45000,"baseAmount":1000000,"status":"DELIVERED","modifyCount":0,"addedAmount":224000,"lateMinutes":0,"serviceFee":62000,"vatAmount":103000,"totalAmount":1389000,"deliveredDate":"2026-12-16"}}
SQL INSERT INTO meal_orders (menu_item_id,company_name,delivery_date,quantity,unit_price,base_amount,added_amount,status) VALUES (1,'QA fixture','2026-12-16',10,45000,3200000,0,'CONFIRMED'); SELECT LAST_INSERT_ID()
36
REQUEST POST /api/orders/36/deliver {"lateMinutes":0}
HTTP 200 {"order":{"id":36,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"QA fixture","deliveryDate":"2026-12-16","quantity":10,"unitPrice":45000,"baseAmount":3200000,"status":"DELIVERED","modifyCount":0,"addedAmount":0,"lateMinutes":0,"serviceFee":150000,"vatAmount":268000,"totalAmount":3618000,"deliveredDate":"2026-12-16"}}
SQL INSERT INTO meal_orders (menu_item_id,company_name,delivery_date,quantity,unit_price,base_amount,added_amount,status) VALUES (1,'QA fixture','2026-12-16',10,45000,106250,0,'CONFIRMED'); SELECT LAST_INSERT_ID()
37
REQUEST POST /api/orders/37/deliver {"lateMinutes":30}
HTTP 200 {"order":{"id":37,"menuItem":{"id":1,"name":"Com ga xoi mo","unitPrice":45000,"dailyLimit":60},"companyName":"QA fixture","deliveryDate":"2026-12-16","quantity":10,"unitPrice":45000,"baseAmount":106250,"status":"DELIVERED","modifyCount":0,"addedAmount":0,"lateMinutes":30,"serviceFee":0,"vatAmount":9000,"totalAmount":115250,"deliveredDate":"2026-12-16"}}
SQL SELECT id,status,late_minutes,service_fee,vat_amount,total_amount,delivered_date FROM meal_orders WHERE id IN (1,2) ORDER BY id
1	DELIVERED	0	68000	113000	1531000	2026-12-16
2	DELIVERED	29	50000	84000	1134000	2026-12-16
SQL INSERT INTO meal_orders(menu_item_id,company_name,delivery_date,quantity,unit_price,base_amount,status,delivered_date,total_amount) VALUES (1,'QA report A','2027-01-16',60,45000,2700000,'DELIVERED','2027-01-17',3000000),(2,'QA report B','2027-01-16',50,50000,2500000,'DELIVERED','2027-01-17',2800000),(7,'QA report C','2027-01-16',10,73005,730050,'DELIVERED','2027-01-17',820000)
SQL SELECT SUM(daily_limit) FROM menu_items
320
REQUEST GET /api/reports/daily?date=2027-01-16
HTTP 200 {"date":"2027-01-16","deliveredOrderCount":3,"deliveredQuantity":120,"occupancyRate":38,"revenue":6620000}
REQUEST GET /api/reports/daily?date=2027-01-17
HTTP 200 {"date":"2027-01-17","deliveredOrderCount":0,"deliveredQuantity":0,"occupancyRate":0,"revenue":0}
PASS: all executed API and SQL assertions.
```
