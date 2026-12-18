# Phase 5 · Kiểm thử và review Đề 05

Đối chiếu phần A của rubric PDF. **PASS** có kết quả chạy hoặc kiểm tra trực tiếp phù hợp. **FAIL** có kết quả sai. **NOT TESTED** chưa có bằng chứng. Đây là kết quả QA cục bộ, điểm chính thức do giảng viên chấm.

## Rubric sản phẩm

| Mục | Tiêu chí | Điểm | Kết quả | Bằng chứng |
| --- | --- | ---: | --- | --- |
| 4.1 | Vượt công suất trả 409, bằng đúng số còn lại tạo được | 2 | PASS | Món #4 ngày 19/12, 10 suất trả 409, 5 suất trả 201. Bộ dữ liệu bổ sung thử đủ bốn trạng thái giữ suất. |
| 4.1 | Lọc ngày, kết hợp trạng thái, ngày sai | 2 | PASS | Ngày 18/12 trả #5, #6, #7, #8; thêm PENDING còn #5, #7. Ngày sai trả 400. |
| 4.1 | Xác nhận đơn PENDING từ TODAY trở đi | 2 | PASS | #2 ngày TODAY và #23 ngày 19/12 đều trả 200, CONFIRMED. |
| 4.1 | Xác nhận sai trạng thái hoặc ngày, đơn vắng | 2 | PASS | Xác nhận lại #2 và xác nhận #24 quá ngày trả 409; ID không tồn tại trả 404. SQL xác nhận #24 vẫn PENDING. |
| 4.1 | Bộ lọc ngày và nút xác nhận trên React | 2 | PASS | Playwright lọc ngày và trạng thái, xác nhận #41, thấy đơn rời danh sách PENDING. |
| 4.2 | Phí đúng khi thêm 1–10 suất | 3 | PASS | #5 thêm 5 suất phí 225.000; #30 thêm 10 suất phí 450.000 VND. |
| 4.2 | Phí đúng từ suất thứ 11 | 3 | PASS | Thêm 11, 15, 30 suất có phí 490.500, 652.500, 1.260.000 VND. |
| 4.2 | Thêm đúng mức còn lại, vượt mức giữ nguyên đơn | 3 | PASS | #5 gửi 46 bị từ chối, còn 40 suất và không có log; gửi 45 trả 200, giữ nguyên tiền suất gốc. |
| 4.2 | Tối đa hai lần và loại suất đã huỷ | 3 | PASS | #9 và lần thứ ba của #30 trả 409. Món mới có 20 PENDING, 15 CONFIRMED, 25 DELIVERED và 50 CANCELLED, còn đúng 10 trên giới hạn 70. |
| 4.2 | Sai trạng thái/ngày, ID vắng, số suất sai | 3 | PASS | Đơn TODAY, DELIVERED, CANCELLED trả 409; ID vắng 404; thiếu, bằng/nhỏ hơn hiện tại, thêm 31, chuỗi và thập phân trả 400. |
| 4.2 | Lịch sử lưu MySQL và xem được trên giao diện | 3 | PASS | SELECT xác nhận log #5 và #41; mở lịch sử #41 sau reload vẫn thấy 5 → 16 và phí 490.500 VND. |
| 4.3 | Phí dịch vụ làm tròn lên và VAT đúng | 2 | PASS | #1 có phí 68.000, VAT 113.000; tạm tính 1.224.000 cho phí 62.000; VAT 8.500 được làm tròn lên 9.000. |
| 4.3 | Phí dịch vụ chạm trần 150.000 | 2 | PASS | Tạm tính 3.200.000 cho phí 150.000 VND. |
| 4.3 | Trễ 29 phút tính phí, 30 phút miễn phí | 2 | PASS | #2 trễ 29 phút có phí 50.000; #34 và #20 trễ 30 phút có phí 0. |
| 4.3 | Giao sai số phút/trạng thái/ngày hoặc ID vắng | 2 | PASS | Âm, số thập phân, chuỗi và null trả 400; PENDING hoặc giao ngày mai trả 409; ID vắng trả 404. |
| 4.3 | Không xác nhận hoặc tăng suất sau khi giao | 1 | PASS | #1 sau khi giao bị chặn xác nhận, tăng suất và giao lại với 409. |
| 4.3 | Quy tắc chốt bếp được đặc tả và thực thi | 2 | PASS | SPEC ghi câu hỏi, quyết định, lý do và ca kiểm. #3 ngày mai trả 409 với thông báo chốt bếp, #5 sau ngày mai vẫn tăng được. |
| 4.3 | Số đơn, số suất, tỷ lệ lấp đầy, doanh thu | 3 | PASS | Seed 15/12 trả 4 đơn, 100 suất, 40%, 5.338.000 VND. Bộ bổ sung trả 120/320 → 38%, doanh thu 6.620.000; thống kê theo ngày giao. |
| 4.3 | Tham số báo cáo sai | 1 | PASS | Thiếu ngày và ngày 30/02 trả 400; ngày không có đơn trả bốn số 0. |
| 4.3 | Báo cáo hiển thị trên React | 2 | PASS | Playwright chọn ngày báo cáo độc lập, kiểm các chỉ tiêu và thấy báo cáo TODAY cập nhật sau khi giao #20. |
| Tích hợp | Hoàn thành các thao tác 4.1–4.3 trên UI, reload giữ dữ liệu | 4 | PASS | Tạo → lọc → xác nhận → tăng → mở lịch sử sau reload; giao #20, reload vẫn thấy tổng tiền và trạng thái. SQL khớp. |
| Tích hợp | Frontend build được, Console không lỗi | 2 | PASS | Vite build thành công; console luồng chuẩn trống. Ca riêng cố ý gây 409 hiển thị banner và chỉ có thông báo HTTP 409 dự kiến. |
| Tích hợp | Tạo đơn, chặn dưới 5 suất, lọc trạng thái | 2 | PASS | Tạo qua React và API trả 201. API chặn 4 suất; trình duyệt xác nhận ràng buộc min. Lọc riêng trạng thái và lọc kết hợp đều chạy được. |
| Tích hợp | Backend chạy bằng Gradle Wrapper với seed gốc | 2 | PASS | Chạy `gradlew.bat --offline --no-daemon bootRun` trong `backend/` trên MySQL 8.0.45 vừa nạp `init.sql`; health 200 báo TODAY 16/12. |

Tổng **24/24 dòng rubric sản phẩm PASS**, không có dòng FAIL hoặc NOT TESTED trong ma trận cục bộ. Bài chấm độc lập và dữ liệu ẩn của giảng viên **NOT TESTED**.

## Chạy lại và kiểm tra dữ liệu

- [Log API và SQL](PHASE5-API.md) có 81 phản hồi. Có 29 mã 200, 6 mã 201, 23 mã 400, 5 mã 404, 17 mã 409 và 1 mã 500 chủ động tạo bằng trigger QA. SELECT trước/sau xác nhận lỗi ghi log làm rollback phiếu và không sinh log.
- [Log Playwright](PHASE5-UI.md) ghi 13 request của các thao tác chính, phản hồi trích trường dùng đối chiếu, Console và SELECT xác nhận. Mã 409 được tạo có chủ đích trong ca hiển thị lỗi, sau khi đã kiểm Console của luồng chuẩn.
- Backend `gradlew.bat --offline --no-daemon build test` với JDK 17.0.19 thành công; `test NO-SOURCE`. Node.js 22.18.0, npm 11.17.0 và Vite 5.4.21 build thành công. Frontend chưa có npm test script.
- Nạp nguyên `init.sql` vào MySQL tách riêng trước khi gọi API. Với chế độ SQL, script kiểm datadir/port trước khi tạo fixture. Ca seed 40% chạy trước khi thêm món QA; sau khi thêm 70 công suất, cùng ngày báo cáo ra 31%, xác nhận mẫu số lấy từ dữ liệu thật.

Chạy từ thư mục gốc, với Backend đang trỏ vào bản mẫu **dùng một lần** vừa nạp và đã xác nhận được phép thay đổi dữ liệu. Script không reset CSDL, yêu cầu xác nhận và kiểm tra các mẫu dữ liệu ban đầu trước khi ghi. Cả chế độ chỉ gọi API và chế độ mở rộng SQL đã được chạy trên Windows PowerShell 5.1, mỗi lượt bắt đầu từ seed gốc nạp lại vào instance tách riêng.

```powershell
.\scripts\Test-Api.ps1 -DisposableSeed -EvidencePath .\phase5-api-local.md
```

Muốn kiểm SQL và các fixture bổ sung, truyền thêm `-MySqlClient`, `-MySqlPort` khác 3306 và `-IsolatedDataDirectory` của MySQL thử nghiệm. Script dùng `MYSQL_PWD` của tiến trình gọi nếu MySQL yêu cầu mật khẩu; log không chứa giá trị này. Chỉ nạp lại seed sau khi dừng Backend và kiểm tra đích là bản mẫu được phép xoá.

## Phản biện sample-agent.diff

Chỉ đọc patch và đối chiếu luồng điều kiện. Hậu quả của patch là kết luận từ mã; cột kiểm chứng trích request đã chạy trên implementation hiện tại để phân biệt được bản sửa. [Bản nháp trong mục 5 phiếu nộp](../submission.md#5-phản-biện-mã-agent--mục-44-sample-agentdiff).

| Đoạn đáng nghi | Hậu quả suy ra từ patch | Ca kiểm và kết quả đúng hiện tại |
| --- | --- | --- |
| Dòng 236 gọi `findByDeliveryDateOrderByIdAsc(date)`; lọc status chỉ ở nhánh `else`. | Khi có cả hai bộ lọc, đơn #6 CONFIRMED và #8 CANCELLED vẫn lọt vào danh sách PENDING. | `GET /api/orders?date=2026-12-18&status=PENDING` trả đúng #5 và #7. |
| Dòng 264 gọi `menuItem.setDailyLimit(...)` khi tính số còn lại. | Tăng #5 trong transaction tính còn 5 rồi sửa entity MySQL đang quản lý từ 60 thành 5; dirty checking có thể ghi đè công suất của món #1, ảnh hưởng cả ngày khác. | POST #5 với `newQuantity=45` trả 200, sau đó `GET /api/menu-items` xác nhận giới hạn món #1 vẫn 60. |
| Dòng 316 dùng `deliveryDate.isBefore(today)` trong tăng suất. | Ngày giao bằng TODAY lọt qua. #1 CONFIRMED ngày 16/12 đang có 30 suất, yêu cầu 31 vẫn có đủ công suất và qua các điều kiện còn lại trong patch. | POST #1 với `newQuantity=31` trước khi giao trả 409. Từ chối cả ngày trước và bằng TODAY. |

Quy tắc chốt bếp ngày mai thuộc quyết định mục 4.3. Ca này được kiểm riêng và không tính thành một trong ba lỗi của patch.

## Review cuối phase và blocker

- Đã bỏ ID món, ngày và số suất mẫu điền sẵn trong form tạo đơn. TODAY đi từ `CATERINGBOX_TODAY` qua cấu hình, bỏ giá trị dự phòng viết cứng. Các hằng số giới hạn, thuế và phí vẫn là quy tắc nghiệp vụ.
- So SHA-256 giữ nguyên `init.sql` và `sample-agent.diff`. Kiểm mã ứng dụng không còn lệnh debug `console.log` hay `System.out`, không thấy mẫu khóa bí mật trong phạm vi dự kiến nộp. Ignore rules bao phủ `.env`, các thư mục build/cache và node_modules.
- MySQL đang cấu hình trong `.env` tại máy trả **1045** khi thăm dò bằng SELECT. Bằng chứng trên đã chạy với instance tách riêng. Để chạy bằng cấu hình cá nhân, cần cập nhật thông tin xác thực MySQL tại máy.
- Repo chưa có commit và các tệp chưa được theo dõi. `git diff --stat` và `git diff --check` theo index trống. Đối chiếu bằng `git diff --no-index` ghi nhận 9 tệp thay đổi trong Phase 5 và 29 tệp so với ZIP gốc, không có lỗi whitespace. Tệp IDE gốc `.idea/` nằm ngoài phạm vi bài nộp. Lịch sử commit và link GitHub thuộc Phase 6.
