# Kế hoạch 120 phút · CateringBox · Đề 05

| Phase | Thời lượng | Trạng thái |
| --- | ---: | --- |
| 1. Tài liệu và môi trường | 10 phút | Tài liệu hoàn tất, xác thực MySQL đang chặn kiểm tra end-to-end |
| 2. Mục 4.1 | 15 phút | Hoàn tất, đã kiểm thử API, MySQL và React |
| 3. Mục 4.2 | 25 phút | Hoàn tất, đã kiểm thử API, MySQL và React |
| 4. Mục 4.3 | 25 phút | Hoàn tất, đã kiểm thử API, MySQL và React |
| 5. Testing, code review và phản biện | 30 phút | Hoàn tất QA cục bộ và chuẩn bị bằng chứng |
| 6. Submission và Git | 15 phút | Hoàn tất bàn giao cục bộ; chờ người nộp xác nhận thông tin và GitHub |
| **Tổng** | **120 phút** | |

Cuối mỗi phase, chạy Gradle `build test`, `npm run build`, `npm run test --if-present` và xem `git status`, `git diff --check`, `git diff --stat`, `git diff`. Xem cả phần staged nếu có. Ghi kết quả chạy thật và các mục chưa kiểm chứng. Các đường dẫn `backend/` và `frontend/` bên dưới thuộc `cateringbox-order/`.

## Phase 1 · Tài liệu và môi trường · 10 phút

- **Tệp** — `AGENTS.md`, `docs/SPEC.md`, `docs/PLAN.md`. Đọc PDF, `submission.md`, source và cấu hình.
- **Task** — Ghi quy ước, chốt hợp đồng API và lịch sử, quyết định giờ chốt bếp, chia phase. Kiểm tra Java, Gradle, Node.js, MySQL, `.env`, build, Vite proxy và health.
- **Nghiệm thu** — Có ba tài liệu, đủ mục 4.1–4.3 và ca biên. Có kết quả thực tế hoặc nguyên nhân chặn đối với từng kiểm tra môi trường. Phase này chỉ thêm tài liệu.
- **Cách kiểm thử** — Đối chiếu ba tài liệu với đề. Chạy Wrapper từ `backend/` với JDK 17, npm từ `frontend/`, dùng SELECT để kiểm tra MySQL, thử `GET /api/health` trực tiếp và qua Vite. Kiểm phạm vi thay đổi.

### Kết quả Phase 1

| Hạng mục | Kết quả |
| --- | --- |
| Tài liệu | Đã đọc PDF Đề 05 và phiếu nộp. Đã khảo sát controller, service, repository, model, DTO, xử lý lỗi, seed và giao diện. Đã tạo ba tệp. [Quyết định giờ chốt bếp](SPEC.md#quyết-định-giờ-chốt-bếp) quy định trả 409 khi tăng suất đơn giao ngày mai. |
| Java và Gradle | Java trên PATH là 21.0.12. Đã chọn JDK 17.0.19 qua `JAVA_HOME` cho phiên kiểm tra. Wrapper 8.10.2 chạy được với cache cục bộ. `.\gradlew.bat --offline --no-daemon build test` → `BUILD SUCCESSFUL`; `test NO-SOURCE` vì starter-kit chưa có test backend. |
| MySQL và `.env` | Client MySQL 8.0.45, dịch vụ `MySQL80` đang chạy, cổng 3306 truy cập được. `.env` có đủ khoá cần dùng, trỏ vào MySQL cục bộ, TODAY đúng `2026-12-16`. Truy vấn chỉ đọc bị từ chối xác thực với mã `1045`; chưa xác nhận được schema hoặc dữ liệu mẫu. |
| Backend và health | Chạy thử `bootRun` từ `backend/` với `ddl-auto=validate`. Backend dừng ở MySQL `1045`; `GET http://localhost:8080/api/health` chưa truy cập được. Cần thông tin xác thực hợp lệ trong `.env` để kiểm tra lại. |
| Frontend và Vite proxy | Node.js 22.18.0, npm 11.17.0, Vite 5.4.21. `npm ci` và `npm run build` thành công. Chạy `npm run test --if-present`; chưa có script test. Trang Vite trả HTTP 200 và có điểm gắn React. `GET /api/health` qua cổng 5173 trả HTTP 200 từ HTTP server mô phỏng trên cổng 8080, xác nhận định tuyến proxy. Tích hợp với backend thật còn vướng lỗi MySQL. |
| Phạm vi và Git | Workspace giải nén không có repository Git, nên các lệnh `git status` và `git diff` theo repository chưa chạy được. Đối chiếu SHA-256 cho thấy 35 tệp gốc ngoài `.env` đều trùng ZIP starter-kit, gồm `sample-agent.diff` và `init.sql`. Đã kiểm whitespace bằng `git diff --no-index --check` cho ba tệp mới. Không reset cơ sở dữ liệu. |

## Phase 2 · Mục 4.1 · 15 phút

- **Tệp** — `MealOrderController.java`, `MealOrderService.java`, `MealOrderRepository.java`, `MenuItemRepository.java`, `JacksonConfig.java`, `GlobalExceptionHandler.java`, `CorsConfig.java`, `frontend/src/api/ordersApi.js`, `frontend/src/App.jsx`, `frontend/src/styles.css`.
- **Task** — Dùng chung phép tính suất còn lại theo món, ngày và trạng thái. Bổ sung điều kiện khi tạo, lọc ngày giao và xác nhận. Nối bộ lọc ngày và nút xác nhận vào giao diện.
- **Nghiệm thu** — Vượt suất trả 409, bằng đúng trả 201. Lọc kết hợp đúng và ngày sai trả 400. Xác nhận đúng ngày và trạng thái, chặn đơn quá khứ hoặc sai trạng thái và trả 404 khi vắng. Tạo đơn và lọc trạng thái cũ vẫn hoạt động.
- **Cách kiểm thử** — Trên schema mẫu đã xác nhận, gọi API cho từng kết quả trên. Thử tạo dưới 5 suất, lọc rỗng, xác nhận hôm nay, ngày đã qua và xác nhận lần hai. Kiểm tra ô lọc và nút xác nhận trên React.

### Kết quả Phase 2

- Build backend với Java 17.0.19 và Gradle Wrapper 8.10.2 thành công. Tác vụ `test` báo `NO-SOURCE`. Frontend build thành công, hiện chưa có npm test script.
- Chạy Spring Boot và Vite với MySQL 8.0.45 tách riêng, nạp nguyên `init.sql`. Health trả TODAY `2026-12-16`. Món 4 ngày `2026-12-19` tạo 10 suất trả 409, tạo 5 suất trả 201. Hai request tranh 5 suất cuối cho một 201 và một 409, dữ liệu giữ đúng giới hạn.
- Lọc ngày `2026-12-18` trên seed gốc trả #5, #6, #7, #8. Lọc cùng `PENDING` trả #5 và #7. Ngày sai và JSON sai kiểu trả 400. Xác nhận #2 đúng TODAY trả 200 và đã lưu `CONFIRMED` vào MySQL. Đơn sai trạng thái/quá ngày trả 409, đơn vắng trả 404.
- Playwright qua Vite xác nhận nút hiện đúng điều kiện, lọc được theo cả hai trường, xác nhận đơn #5, giữ bộ lọc và đọc lại trạng thái sau khi tải trang. Bổ sung origin loopback `http://127.0.0.1:5173` vào CORS sau khi lượt đầu phát hiện POST qua địa chỉ này trả 403. Console không có lỗi trong lượt chạy lại. [Log kiểm thử để dùng cho submission.md](PHASE2-TESTS.md).
- Khi kiểm tra cuối phase, repository đã có `.git` nhưng chưa có commit hay tệp staged, nên `git diff --stat` không có đầu ra. `git diff --no-index --stat` đối chiếu bản gốc và tài liệu Phase 1 cho thấy 12 tệp thay đổi, `--check` sạch. Giữ nguyên `init.sql`, `sample-agent.diff` và cấu hình MySQL hiện có.

## Phase 3 · Mục 4.2 · 25 phút

- **Tệp** — `MealOrderController.java`, `MealOrderService.java`, `ChangeQuantityRequest.java`, `ChangeQuantityResponse.java`, `QuantityChangeLog.java`, `QuantityChangeLogRepository.java`, `ordersApi.js`, `App.jsx`, `styles.css`.
- **Task** — Tạo entity và bảng lịch sử. Ghi đơn và log trong cùng giao dịch, dùng chung kiểm tra công suất và khoá cần thiết. Tính phí theo bậc, bổ sung hai API và giao diện tăng suất/xem lịch sử.
- **Nghiệm thu** — Phí, suất, lượt và lịch sử khớp đặc tả. Seed đã có lượt tăng tiếp tục được tính giới hạn. Các lỗi 400/404/409 không đổi đơn hay tạo log. Lịch sử còn sau khi tải lại.
- **Cách kiểm thử** — Gọi API với 1/10/11/15/30/31 suất thêm, chạm/vượt công suất, lần thứ ba, số suất sai, trạng thái/ngày sai, ID không tồn tại. Đọc log qua API và MySQL, gửi tạo đơn và tăng suất đồng thời cho công suất cuối, thử tải lại trang.

### Kết quả Phase 3

- Backend build thành công bằng JDK 17.0.19 và Gradle Wrapper 8.10.2. Tác vụ `test` báo `NO-SOURCE`. Frontend build thành công với Vite 5.4.21, hiện chưa có npm test script.
- MySQL 8.0.45 tách riêng nạp `init.sql` gốc; Hibernate tự tạo bảng `quantity_change_logs` có FK và chỉ mục `(order_id, id)`. Đơn seed chưa có log trả lịch sử rỗng, kể cả #9 đã có hai lần tăng.
- Các mức thêm 1/10/11/15/30 suất ở đơn giá 45.000 VND lần lượt cho phí 45.000/450.000/490.500/652.500/1.260.000 VND. Kiểm thêm giá lẻ, menu đổi giá, `baseAmount` giữ nguyên và lịch sử tăng theo ID. Đơn #5 tăng đúng 5 suất trả 200; các ca vượt công suất, hết lượt, sai trạng thái/ngày trả 409, dữ liệu sai trả 400 và ID vắng trả 404.
- Dùng trigger thử nghiệm làm lỗi ghi log, SQL xác nhận cả đơn và lịch sử giữ nguyên. Tạo đơn và tăng suất đồng thời chỉ cho một request thành công khi còn đúng 5 suất; tổng giữ không vượt giới hạn. Trigger và fixture chỉ dùng trên MySQL thử nghiệm.
- Playwright qua Vite tăng đơn #7 từ 20 lên 21, hiển thị phí 48.000 VND và giữ hai bộ lọc. Reload rồi mở lại lịch sử đọc đúng dữ liệu đã đối chiếu bằng SQL. Console không có lỗi. [Log kiểm thử để dùng cho submission.md](PHASE3-TESTS.md).
- Đã chạy `git diff --stat`. Repo chưa có baseline hoặc tệp staged nên dùng `git diff --no-index --stat` và `--check` đối chiếu snapshot trước Phase 3. Giữ nguyên `init.sql`, `sample-agent.diff` và MySQL đang dùng.

## Phase 4 · Mục 4.3 · 25 phút

- **Tệp** — `MealOrderController.java`, `MealOrderService.java`, `MealOrderRepository.java`, `MenuItemRepository.java`, `DeliverOrderRequest.java`, `ReportController.java`, `DailyReportResponse.java`, `ordersApi.js`, `App.jsx`, `styles.css`.
- **Task** — Tính phí dịch vụ/VAT, ghi nhận giao đơn, kiểm hồi quy giờ chốt bếp, tổng hợp báo cáo, nối nút giao và bộ chọn ngày báo cáo.
- **Nghiệm thu** — Giao đúng ngày và trạng thái, các khoản làm tròn và chạm trần đúng. Sau giao tăng suất/xác nhận trả 409. Tăng suất ngày mai trả 409. Báo cáo đúng chỉ tiêu, giới hạn theo ngày giao.
- **Cách kiểm thử** — Gọi API giao với phút bỏ trống, 29, 30, sai kiểu hoặc âm. Kiểm phí làm tròn lên, chạm trần, VAT ở ranh giới, sai ngày/trạng thái và đơn vắng. Thử chốt bếp bằng hai ngày liên tiếp. So báo cáo ngày mẫu với SELECT, thử ngày không có đơn và ngày thiếu/sai, kiểm UI sau tải lại.

### Kết quả Phase 4

- Backend build thành công với JDK 17.0.19 và Gradle Wrapper 8.10.2; tác vụ `test` báo `NO-SOURCE`. Frontend build thành công với Vite 5.4.21; hiện chưa có npm test script.
- MySQL 8.0.45 tách riêng nạp `init.sql` gốc. Đơn #1 giao không body trả 200, lưu 0 phút trễ, phí 68.000 VND, VAT 113.000 VND và tổng 1.531.000 VND. Ca tạm tính 1.224.000 và 3.200.000 cho phí 62.000 và 150.000. Trễ 29 phút có phí, trễ 30 phút phí bằng 0, VAT đúng ở ngưỡng 500 VND.
- Đã kiểm dữ liệu sai kiểu và vượt giới hạn cột tiền trả 400, đơn vắng trả 404, sai ngày/trạng thái trả 409. Đơn đã giao bị chặn xác nhận, tăng suất và giao lại. Hai request giao đồng thời chỉ một request thành công. Ca chốt bếp từ Phase 3 vẫn đạt.
- Báo cáo 15/12/2026 khớp SQL trên seed gốc với 4 đơn, 100 suất, 40%, doanh thu 5.338.000 VND. Đã kiểm ngày thiếu/sai, ngày rỗng, công suất 0, tỷ lệ 37,5% lên 38% và truy vấn đúng theo ngày giao.
- Playwright qua Vite xác nhận bộ chọn báo cáo độc lập với bộ lọc đơn. Giao đơn #20 trễ 30 phút cập nhật bảng, chi tiết tiền và báo cáo TODAY. Tải lại vẫn thấy đơn đã giao; Console không lỗi. [Log kiểm thử để dùng cho submission.md](PHASE4-TESTS.md).
- Đã chạy `git diff --stat`. Repo chưa có baseline hoặc tệp staged nên dùng `git diff --no-index --stat` và `--check` đối chiếu snapshot trước Phase 4. Giữ nguyên schema đơn hàng, `init.sql`, `sample-agent.diff` và MySQL đang dùng.

## Phase 5 · Testing, code review và phản biện · 30 phút

- **Tệp** — `scripts/Test-Api.ps1`, `docs/PHASE5-*.md`, `MealOrderService.java`, `application.properties`, `App.jsx`, `submission.md` mục 2–5. Đọc `sample-agent.diff`.
- **Task** — Rà hồi quy 4.1–4.3, kiểm lại với dữ liệu khác seed trên cơ sở dữ liệu thử nghiệm đã xác nhận, xem log/Console và ghi bằng chứng thật. Phản biện đúng ba lỗi trong diff, mỗi lỗi có đoạn mã, hậu quả minh hoạ và cách sửa.
- **Nghiệm thu** — Có ca thành công và lỗi cho cả ba mục, thao tác React qua proxy và dữ liệu tồn tại khi tải lại, build thành công, Console không có lỗi ứng dụng. Mục 5 của phiếu nộp đủ ba dòng.
- **Cách kiểm thử** — Chạy Gradle build/test, Vite build, smoke health thật, kịch bản HTTP và giao diện. So các request/response đã lưu với dữ liệu trong MySQL và so diff với phạm vi đặc tả.

### Kết quả Phase 5

- [Ma trận rubric](PHASE5-QA.md) ghi 24/24 dòng sản phẩm PASS trong môi trường QA. Đã sửa giá trị mẫu điền sẵn ở form tạo đơn và bỏ TODAY dự phòng trong code; giữ giá trị từ `CATERINGBOX_TODAY`.
- [Script PowerShell](../scripts/Test-Api.ps1) chạy lại được trên seed mới. Đã chạy cả chế độ API và chế độ có SQL; [log đầy đủ](PHASE5-API.md) có 81 phản hồi, gồm ca rollback có chủ đích. `gradlew.bat bootRun` thành công với `init.sql` gốc trên MySQL 8 tách riêng, Gradle build/test và Vite build thành công.
- [Log Playwright](PHASE5-UI.md) xác nhận đủ luồng tạo, lọc, xác nhận, tăng suất, lịch sử, giao, báo cáo, reload và banner lỗi. Console luồng chuẩn không lỗi. SQL đối chiếu được dữ liệu ghi từ giao diện.
- Đã bổ sung bằng chứng ở mục 2–4 và điền bản nháp ba lỗi mục 5 trong `submission.md`. Giữ nguyên `sample-agent.diff` và `init.sql`. Đã kiểm ignore rules và diff. MySQL theo `.env` cục bộ vẫn trả 1045, repo chưa có commit; các bước lịch sử Git, thông tin cá nhân và link nộp để Phase 6.

## Phase 6 · Submission và Git · 15 phút

- **Tệp** — `README.md`, `submission.md`, ignore rules ở thư mục gốc nếu cần, lịch sử Git và metadata bài nộp.
- **Task** — Kiểm lịch sử gồm commit đầu đúng starter-kit chưa sửa (đối chiếu ZIP gốc, bỏ tệp mật khẩu), sau đó ít nhất ba commit tiến độ. Nếu chưa có commit đầu, dựng baseline từ ZIP gốc trước khi ghi các commit tiến độ. Điền thông tin, đường dẫn tài liệu, điểm quyết định giờ chốt bếp và kết quả build/Git. Đưa bài lên repository GitHub cá nhân theo tên lớp và dùng link để nộp.
- **Nghiệm thu** — Có phiếu nộp đầy đủ, bằng chứng thật, build frontend thành công và cây làm việc sạch. Lịch sử không chứa bí mật hay thư mục sinh khi build. Repository và link nộp đúng tên/đích.
- **Cách kiểm thử** — Chạy `git log --oneline`, `git diff --stat <commit đầu> HEAD`, `git status`, kiểm cả các tệp được theo dõi và lịch sử commit, chạy `npm run build`. Kiểm tra link và commit trên GitHub khi có quyền truy cập.

### Kết quả bàn giao

- Đã hoàn thiện README, đối chiếu bằng chứng mục 2–4 với log chạy thật và kiểm tra ba dòng phản biện mục 5. Các kết luận về mã trong patch là kết quả đọc mã. Bằng chứng HTTP/SQL do bản đã sửa tạo ra.
- Java 17.0.19, Gradle Wrapper 8.10.2, build backend và `npm run build` đều đã kiểm tra thành công. Health, danh sách và báo cáo trả dữ liệu từ backend cục bộ. TODAY vẫn là `2026-12-16`, `init.sql` và `sample-agent.diff` giữ nguyên. Chưa phát hiện chức năng thiếu trong phạm vi 4.1–4.3 đã kiểm.
- Commit đầu `dfa3402` lấy từ ZIP gốc, bỏ `.env`. Các nhóm thay đổi được commit sau khi hoàn thành phase với ngày ghi commit thực. Kết quả Git ở mốc trước khi cập nhật tài liệu cuối nằm trong mục 6 của phiếu nộp.
- **Người nộp cần làm** — Xác nhận ba dòng phản biện, điền họ tên/lớp/link, xác nhận repository đúng tên theo đề. `origin` hiện có hậu tố `Hackathon05`, trong khi đề yêu cầu `_AIDD_Hackathon01`. Sau khi push, mở repository để kiểm tra nhánh, mã nguồn và `submission.md`, rồi nộp link. Bộ dữ liệu chấm riêng của giảng viên chưa được chạy.
