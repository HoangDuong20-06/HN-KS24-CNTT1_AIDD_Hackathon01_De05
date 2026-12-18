# Đặc tả CateringBox · Hackathon 01 · Đề 05

Mục tiêu là giúp nhân viên bếp tạo, xác nhận, tăng suất, giao đơn và xem báo cáo theo ngày giao qua React, với dữ liệu bền vững trong MySQL. Thứ tự triển khai là quản lý đơn (4.1), tăng suất và lịch sử (4.2), giao đơn và báo cáo (4.3).

## Quy ước chung

- TODAY đọc từ `CATERINGBOX_TODAY` (`2026-12-16`). Ngày đầu vào phải đúng `YYYY-MM-DD` và là ngày lịch hợp lệ. Các trường số nguyên trong JSON dùng kiểu số nguyên, kể cả khi giá trị chuỗi hoặc số thập phân có thể ép kiểu.
- Suất giữ của một món trong ngày giao là tổng `quantity` của các đơn cùng món, cùng ngày, có trạng thái `PENDING`, `CONFIRMED` hoặc `DELIVERED`. Còn lại = `max(0, dailyLimit − suất giữ)`. `CANCELLED` không giữ suất. Với tăng suất, tổng đã giữ bao gồm số suất hiện tại của đơn, sau đó so **phần tăng** với số còn lại.
- Khi tạo đơn, chụp `unitPrice` từ món và lưu `baseAmount = quantity × unitPrice`. Tăng suất dùng giá đã chụp và giữ nguyên `baseAmount`. Tiền trả và lưu là số nguyên VND, dùng phép toán trung gian đủ lớn.
- Các lỗi nghiệp vụ trả `{"error":"..."}` với `400` cho dữ liệu sai, `404` cho ID hợp lệ nhưng không tồn tại và `409` cho vi phạm quy tắc hoặc trạng thái. Request lỗi không được thay đổi đơn hay lịch sử. Giữ thứ tự danh sách theo ID tăng dần.
- Đối tượng `order` giữ cấu trúc starter-kit gồm `id`, `menuItem`, `companyName`, `deliveryDate`, `quantity`, `unitPrice`, `baseAmount`, `status`, `modifyCount`, `addedAmount`, `lateMinutes`, `serviceFee`, `vatAmount`, `totalAmount`, `deliveredDate`.
- Giữ `GET /api/health` → `200 {"ok":true,"today":"2026-12-16"}` và `GET /api/menu-items` → `200 {"menuItems":[...]}`. Giữ request và response API tạo đơn và lọc trạng thái cũ.

## 4.1 Tạo đơn, lọc theo ngày giao và xác nhận

| API | Request và quy tắc | Response |
| --- | --- | --- |
| `POST /api/orders` | JSON `{menuItemId, companyName, deliveryDate, quantity}`. Tên công ty sau khi trim phải có 1–100 ký tự, món phải tồn tại, ngày giao > TODAY, số suất nguyên ≥ 5. Kiểm tra suất còn lại trước khi lưu đơn `PENDING`. | `201 {"order":{...}}`. `400` dữ liệu thiếu/sai, `404` món vắng, `409` vượt suất còn lại. |
| `GET /api/orders?status=&date=` | Hai bộ lọc tuỳ chọn, kết hợp AND. Bỏ qua tham số bỏ trống hoặc vắng. `status` nhận một trong bốn trạng thái viết hoa. `date` khớp chính xác `deliveryDate`. | `200 {"orders":[...]}`, mảng rỗng nếu không khớp. `400` nếu ngày hoặc trạng thái không hợp lệ. |
| `POST /api/orders/{id}/confirm` | Không cần body. Chỉ chuyển `PENDING → CONFIRMED` nếu `deliveryDate ≥ TODAY`. | `200 {"order":{...}}`. `400` ID sai định dạng, `404` đơn vắng, `409` sai trạng thái hoặc ngày giao đã qua. |

**Nghiệm thu.** Tạo bằng đúng suất còn lại → `201`, vượt một suất → `409`. Kiểm tra suất giữ theo đúng món và ngày, kể cả trạng thái đã giao và đã huỷ. Tạo 4 suất hoặc giao hôm nay → `400`. Lọc theo từng bộ lọc, cả hai, ngày không có đơn và ngày như `2026-02-30`. Xác nhận đơn hôm nay và tương lai, thử ngày quá khứ, đơn vắng và xác nhận lại. React có ô lọc ngày giao, nút **Xác nhận** cho đơn đủ điều kiện, hiển thị lỗi API và làm mới danh sách với bộ lọc hiện tại sau khi ghi.

## 4.2 Tăng suất và lịch sử

| API | Request và quy tắc | Response |
| --- | --- | --- |
| `POST /api/orders/{id}/quantity` | JSON `{"newQuantity":<số nguyên>}`. `delta = newQuantity − quantity` phải trong [1, 30]. Đơn `PENDING` hoặc `CONFIRMED`, giao sau TODAY, qua kiểm tra chốt bếp ở 4.3, `modifyCount < 2` và `delta ≤ suất còn lại`. | `200 {"order":{...},"fee":<VND>,"history":[...]}`. `400` ID sai định dạng hoặc giá trị thiếu/sai, `404` đơn vắng, `409` vi phạm trạng thái, ngày, lượt hoặc công suất. |
| `GET /api/orders/{id}/history` | Đọc lịch sử cho đơn tồn tại ở mọi trạng thái. Mỗi bản ghi có `id`, `oldQuantity`, `newQuantity`, `addedQuantity`, `fee`, `changedDate`. | `200 {"history":[...]}`, theo ID bản ghi tăng dần. Đơn chưa có log trả `[]`. `400` ID sai định dạng, `404` đơn vắng. |

- Phí mỗi lần = `min(delta, 10) × unitPrice + max(delta − 10, 0) × unitPrice × 90%`. Nếu phát sinh phần lẻ VND, làm tròn nửa lên trên tổng phí của lần đó. Ví dụ thêm 15 suất giá 45.000 VND có phí 652.500 VND. Bậc giá bắt đầu lại mỗi lần tăng.
- Thành công cập nhật `quantity`, tăng `modifyCount` một đơn vị, cộng `fee` vào `addedAmount` và ghi một log với `changedDate = TODAY`. Giữ nguyên trạng thái, giá gốc và tiền suất gốc. Dùng cùng giao dịch cho đơn và log. Đồng bộ các thao tác ghi để hai request cùng lúc không bán vượt suất hoặc vượt giới hạn số lần tăng.

### Bảng `quantity_change_logs`

| Cột | Kiểu và ràng buộc |
| --- | --- |
| `id` | `BIGINT`, PK, auto increment |
| `order_id` | `BIGINT NOT NULL`, FK tới `meal_orders(id)` |
| `old_quantity`, `new_quantity`, `added_quantity` | `INT NOT NULL`; tăng từ 1 đến 30 và `added_quantity = new_quantity - old_quantity` |
| `fee` | `BIGINT NOT NULL`, phí nguyên VND ≥ 0 |
| `changed_date` | `DATE NOT NULL`, ngày hệ thống thực hiện |

Chỉ mục `(order_id, id)` phục vụ truy vấn lịch sử đúng thứ tự. Tạo bảng từ entity bằng cấu hình Hibernate của starter-kit. Dữ liệu seed đã tăng suất vẫn giữ `modifyCount` và `addedAmount`, lịch sử liệt kê các lần có bản ghi thật.

**Nghiệm thu.** Thử thêm 1, 10, 11, 30, 31 suất, thêm bằng/vượt đúng số suất còn lại, lần thứ hai và lần thứ ba, món có đơn đã huỷ, đơn đã đến/quá ngày, sai trạng thái, ID vắng, số suất thiếu/bằng cũ/nhỏ hơn/số lẻ. So phí của cả hai bậc, kiểm tra `baseAmount` giữ nguyên, `addedAmount` cộng đúng và lỗi không sinh log. React có nút **Tăng suất** và xem lịch sử từng đơn. Tải lại trang vẫn xem được số suất và lịch sử từ MySQL.

## 4.3 Giao đơn và báo cáo

| API | Request và quy tắc | Response |
| --- | --- | --- |
| `POST /api/orders/{id}/deliver` | Body tuỳ chọn `{"lateMinutes":<số nguyên ≥ 0>}`. Mặc định 0 khi bỏ trường hoặc body. Chỉ giao đơn `CONFIRMED` có `deliveryDate = TODAY`. | `200 {"order":{...}}` với `DELIVERED` và các trường tiền đã lưu. `400` ID sai định dạng hoặc số phút sai (kể cả `null` tường minh), `404` đơn vắng, `409` sai trạng thái hoặc ngày. |
| `GET /api/reports/daily?date=` | Bắt buộc `date` hợp lệ. Chọn đơn `DELIVERED` có `deliveryDate = date`. | `200 {"date":"YYYY-MM-DD","deliveredOrderCount":0,"deliveredQuantity":0,"occupancyRate":0,"revenue":0}` với số liệu thực tế. `400` ngày thiếu/rỗng/sai. |

- **Giao đơn.** Tạm tính = `baseAmount + addedAmount`. Nếu trễ < 30 phút, phí dịch vụ = 5% tạm tính, làm tròn **lên** đến nghìn rồi áp trần 150.000 VND. Trễ ≥ 30 phút có phí dịch vụ 0. VAT = 8% × (tạm tính + phí dịch vụ), làm tròn đến nghìn gần nhất, phần lẻ từ 500 VND làm tròn lên. Tổng = tạm tính + phí dịch vụ + VAT. Ghi `lateMinutes`, `serviceFee`, `vatAmount`, `totalAmount`, `deliveredDate = TODAY` và trạng thái `DELIVERED` trong cùng giao dịch.
- **Báo cáo.** Đếm đơn đã giao và cộng `quantity`. `occupancyRate` = tổng suất đã giao × 100 / tổng `dailyLimit` của **mọi** món, làm tròn nguyên (0,5 làm tròn lên), quy ước 0% khi mẫu số bằng 0. `revenue` = tổng `totalAmount` đã lưu, kể cả với đơn seed. Ngày không có đơn đã giao trả bốn chỉ tiêu bằng 0.

### Quyết định giờ chốt bếp

- **Câu hỏi nghiệp vụ.** Có cho phép tăng suất đơn giao ngày mai sau khi bếp đã chốt không?
- **Quyết định.** Không. Bếp chốt lúc 15:00 ngày liền trước ngày giao. Hệ thống chỉ có ngày nên coi đơn giao `TODAY + 1` đã qua giờ chốt. Request tăng suất hợp lệ về các điều kiện khác trả `409 {"error":"Kitchen cutoff has passed"}`; giữ nguyên đơn và lịch sử. Tạo và xác nhận vẫn theo 4.1.
- **Lý do.** Giữ số suất đã chốt để bếp chuẩn bị nguyên liệu và nhân lực theo kế hoạch.
- **Ca kiểm.** Với TODAY là 16/12/2026, dùng đơn `CONFIRMED` giao ngày 17/12 còn suất và còn lượt, gửi số suất mới bằng số cũ + 1, kiểm `409` và đối chiếu số suất, lượt, phí, log trước/sau. Đơn đủ điều kiện giao ngày 18/12 với cùng mức tăng trả `200`. Đơn giao hôm nay bị chặn theo 4.2.

**Nghiệm thu.** Giao đúng ngày với phút trễ bỏ qua, 0, 29 và 30. Tạm tính 1.350.000 VND giao đúng giờ cho phí 68.000, VAT 113.000, tổng 1.531.000 VND. Kiểm tra phí 62.000 ở tạm tính 1.224.000, phí chạm trần ở 3.200.000 và VAT làm tròn lên khi phần lẻ đúng 500. Thử phút âm/số lẻ/chuỗi, sai ngày (cả trước và sau), đơn chưa xác nhận, ID vắng và giao lại. Sau giao, xác nhận và tăng suất đều trả `409`. Kiểm báo cáo ngày mẫu 15/12/2026 (4 đơn, 100 suất, 40%, 5.338.000 VND), ngày rỗng, ngày thiếu/sai và tỷ lệ 37,5% lên 38%. React có thao tác **Giao đơn**, hiển thị các khoản tiền, bộ chọn ngày báo cáo và bốn chỉ tiêu. Tải lại trang giữ nguyên kết quả giao.

## Phạm vi

- Thực hiện Backend, MySQL và React cho 4.1–4.3. Tài liệu, phản biện mã và bằng chứng nộp bài theo 4.4–4.5 thực hiện theo [kế hoạch](PLAN.md).
- Ngoài phạm vi sản phẩm gồm quản trị thực đơn, xác thực/phân quyền, huỷ đơn, giảm suất, sửa ngày giao, đồng hồ giờ thực, xuất báo cáo và phục dựng lịch sử từ seed. Giữ nguyên starter-kit về stack, API nền và dữ liệu seed.
