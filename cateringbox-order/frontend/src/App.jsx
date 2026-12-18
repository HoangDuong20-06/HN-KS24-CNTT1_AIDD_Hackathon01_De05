import { Fragment, useEffect, useRef, useState } from "react";
import {
  changeQuantity, confirmOrder, createOrder, deliverOrder, fetchDailyReport, fetchHealth, fetchMenuItems,
  fetchOrderHistory, fetchOrders,
} from "./api/ordersApi";

const INITIAL_FORM = {
  menuItemId: "",
  companyName: "",
  deliveryDate: "",
  quantity: "",
};

const STATUS_LABELS = {
  PENDING: "Chờ xác nhận",
  CONFIRMED: "Đã xác nhận",
  DELIVERED: "Đã giao",
  CANCELLED: "Đã huỷ",
};

const ORDERS_PER_PAGE = 10;

const money = (value) => `${Number(value || 0).toLocaleString("vi-VN")} VND`;

function DeliveryAmounts({ order }) {
  return (
    <dl className="delivery-amounts">
      <dt>Tiền suất</dt><dd>{money(order.baseAmount)}</dd>
      <dt>Tiền tăng suất</dt><dd>{money(order.addedAmount)}</dd>
      <dt>Phí dịch vụ</dt><dd>{money(order.serviceFee)}</dd>
      <dt>VAT</dt><dd>{money(order.vatAmount)}</dd>
      <dt><strong>Tổng tiền</strong></dt><dd><strong>{money(order.totalAmount)}</strong></dd>
    </dl>
  );
}

function nextDate(date) {
  const next = new Date(`${date}T00:00:00Z`);
  next.setUTCDate(next.getUTCDate() + 1);
  return next.toISOString().slice(0, 10);
}

export default function App() {
  const [today, setToday] = useState("");
  const [menuItems, setMenuItems] = useState([]);
  const [orders, setOrders] = useState([]);
  const [orderPage, setOrderPage] = useState(1);
  const [form, setForm] = useState(INITIAL_FORM);
  const [filters, setFilters] = useState({ status: "", date: "" });
  const [banner, setBanner] = useState(null);
  const [confirmingId, setConfirmingId] = useState(null);
  const [quantityForm, setQuantityForm] = useState(null);
  const [changingQuantity, setChangingQuantity] = useState(false);
  const [orderHistory, setOrderHistory] = useState(null);
  const [deliveryForm, setDeliveryForm] = useState(null);
  const [delivering, setDelivering] = useState(false);
  const [reportDate, setReportDate] = useState("");
  const [dailyReport, setDailyReport] = useState(null);
  const [reportLoading, setReportLoading] = useState(false);
  const currentFilters = useRef(filters);
  const latestRefresh = useRef(0);
  const latestHistoryRequest = useRef(0);
  const latestReportRequest = useRef(0);
  const activeReportDate = useRef("");
  const kitchenCutoffDate = today ? nextDate(today) : "";
  const orderPageCount = Math.max(1, Math.ceil(orders.length / ORDERS_PER_PAGE));
  const firstOrderIndex = (orderPage - 1) * ORDERS_PER_PAGE;
  const visibleOrders = orders.slice(firstOrderIndex, firstOrderIndex + ORDERS_PER_PAGE);

  async function refreshList({ showOrderId } = {}) {
    const refreshId = ++latestRefresh.current;
    try {
      const [healthData, ordersData] = await Promise.all([fetchHealth(), fetchOrders(currentFilters.current)]);
      if (refreshId !== latestRefresh.current) return;
      setToday(healthData.today);
      setOrders(ordersData.orders);
      const pageCount = Math.max(1, Math.ceil(ordersData.orders.length / ORDERS_PER_PAGE));
      const orderIndex = showOrderId === undefined ? -1 : ordersData.orders.findIndex((order) => order.id === showOrderId);
      setOrderPage((page) => orderIndex < 0 ? Math.min(page, pageCount) : Math.floor(orderIndex / ORDERS_PER_PAGE) + 1);
    } catch (err) {
      if (refreshId === latestRefresh.current) setBanner({ type: "err", text: err.message });
    }
  }

  useEffect(() => {
    refreshList();
    fetchMenuItems()
      .then((data) => setMenuItems(data.menuItems))
      .catch((err) => setBanner({ type: "err", text: err.message }));
  }, []);

  async function handleCreate(event) {
    event.preventDefault();
    try {
      const data = await createOrder({ ...form, menuItemId: Number(form.menuItemId), quantity: Number(form.quantity) });
      setBanner({ type: "ok", text: `Đã tạo đơn #${data.order.id}` });
      setForm(INITIAL_FORM);
      await refreshList({ showOrderId: data.order.id });
    } catch (err) {
      setBanner({ type: "err", text: err.message });
    }
  }

  async function handleConfirm(id) {
    setConfirmingId(id);
    try {
      const { order } = await confirmOrder(id);
      setBanner({ type: "ok", text: `Đã xác nhận đơn #${order.id}` });
      await refreshList();
    } catch (err) {
      setBanner({ type: "err", text: err.message });
    } finally {
      setConfirmingId(null);
    }
  }

  async function refreshReport(date) {
    const requestId = ++latestReportRequest.current;
    activeReportDate.current = date;
    setReportLoading(true);
    try {
      const report = await fetchDailyReport(date);
      if (requestId === latestReportRequest.current) setDailyReport(report);
    } catch (err) {
      if (requestId === latestReportRequest.current) {
        setDailyReport(null);
        setBanner({ type: "err", text: err.message });
      }
    } finally {
      if (requestId === latestReportRequest.current) setReportLoading(false);
    }
  }

  function changeReportDate(date) {
    latestReportRequest.current++;
    activeReportDate.current = "";
    setReportLoading(false);
    setDailyReport(null);
    setReportDate(date);
  }

  async function handleDeliver(event) {
    event.preventDefault();
    setDelivering(true);
    try {
      const lateMinutes = deliveryForm.value === "" ? undefined : Number(deliveryForm.value);
      const { order } = await deliverOrder(deliveryForm.id, lateMinutes);
      setBanner({ type: "ok", text: `Đã giao đơn #${order.id}. Tổng tiền ${money(order.totalAmount)}.` });
      setDeliveryForm(null);
      const reportRefresh = activeReportDate.current === order.deliveryDate
        ? refreshReport(order.deliveryDate)
        : null;
      await Promise.all([refreshList(), reportRefresh]);
    } catch (err) {
      setBanner({ type: "err", text: err.message });
    } finally {
      setDelivering(false);
    }
  }

  async function handleChangeQuantity(event) {
    event.preventDefault();
    setChangingQuantity(true);
    try {
      const { order, fee, history } = await changeQuantity(quantityForm.id, Number(quantityForm.value));
      setBanner({
        type: "ok",
        text: `Đã tăng đơn #${order.id} lên ${order.quantity} suất (lần ${order.modifyCount}). Phí lần này ${money(fee)}. Tiền suất + tăng suất ${money(order.baseAmount + order.addedAmount)}.`,
      });
      setQuantityForm(null);
      latestHistoryRequest.current++;
      setOrderHistory({ id: order.id, entries: history });
      await refreshList();
    } catch (err) {
      setBanner({ type: "err", text: err.message });
    } finally {
      setChangingQuantity(false);
    }
  }

  async function showHistory(id) {
    const requestId = ++latestHistoryRequest.current;
    setOrderHistory({ id, entries: null });
    try {
      const { history } = await fetchOrderHistory(id);
      if (requestId === latestHistoryRequest.current) {
        setOrderHistory({ id, entries: history });
      }
    } catch (err) {
      if (requestId === latestHistoryRequest.current) {
        setOrderHistory(null);
        setBanner({ type: "err", text: err.message });
      }
    }
  }

  function closeHistory() {
    latestHistoryRequest.current++;
    setOrderHistory(null);
  }

  function changeFilter(field, value) {
    const next = { ...currentFilters.current, [field]: value };
    currentFilters.current = next;
    setFilters(next);
    setOrderPage(1);
    refreshList();
  }

  return (
    <div>
      <h1>CateringBox</h1>
      <div className="meta">Đặt suất ăn cho công ty · Ngày hệ thống: {today || "..."}</div>

      {banner && <div className={`banner ${banner.type}`}>{banner.text}</div>}

      <div className="card">
        <h3>Tạo đơn suất ăn</h3>
        <form className="form-grid" onSubmit={handleCreate}>
          <select aria-label="Món ăn" required value={form.menuItemId}
            onChange={(e) => setForm({ ...form, menuItemId: e.target.value })}>
            <option value="" disabled>Chọn món</option>
            {menuItems.map((item) => (
              <option key={item.id} value={item.id}>
                {item.name} ({money(item.unitPrice)}/suất, {item.dailyLimit} suất/ngày)
              </option>
            ))}
          </select>
          <input
            aria-label="Tên công ty"
            placeholder="Tên công ty"
            required
            value={form.companyName}
            onChange={(e) => setForm({ ...form, companyName: e.target.value })}
          />
          <span />
          <label>
            Ngày giao <input type="date" required value={form.deliveryDate} onChange={(e) => setForm({ ...form, deliveryDate: e.target.value })} />
          </label>
          <label>
            Số suất <input type="number" min="5" step="1" required value={form.quantity} onChange={(e) => setForm({ ...form, quantity: e.target.value })} />
          </label>
          <button type="submit">Tạo đơn</button>
        </form>
      </div>

      <section className="card" aria-labelledby="daily-report-heading">
        <h3 id="daily-report-heading">Báo cáo giao đơn</h3>
        <form className="order-actions" onSubmit={(event) => { event.preventDefault(); refreshReport(reportDate); }}>
          <label>
            Ngày báo cáo
            <input type="date" required value={reportDate} onChange={(event) => changeReportDate(event.target.value)} />
          </label>
          <button type="submit" disabled={reportLoading}>Xem báo cáo</button>
        </form>
        <div aria-live="polite">
          {reportLoading && <p>Đang tải báo cáo…</p>}
          {dailyReport && (
            <dl className="report-metrics">
              <div><dt>Số đơn đã giao</dt><dd>{dailyReport.deliveredOrderCount}</dd></div>
              <div><dt>Số suất đã giao</dt><dd>{dailyReport.deliveredQuantity}</dd></div>
              <div><dt>Tỷ lệ lấp đầy</dt><dd>{dailyReport.occupancyRate}%</dd></div>
              <div><dt>Doanh thu</dt><dd>{money(dailyReport.revenue)}</dd></div>
            </dl>
          )}
        </div>
      </section>

      <div className="card">
        <div className="filter-row">
          <select aria-label="Lọc theo trạng thái" value={filters.status} onChange={(e) => changeFilter("status", e.target.value)}>
            <option value="">Tất cả trạng thái</option>
            {Object.entries(STATUS_LABELS).map(([value, label]) => (
              <option key={value} value={value}>{label}</option>
            ))}
          </select>
          <label>
            Ngày giao
            <input type="date" value={filters.date} onChange={(e) => changeFilter("date", e.target.value)} />
          </label>
        </div>
        <table aria-label="Danh sách đơn">
          <thead>
            <tr>
              <th>ID</th><th>Món</th><th>Công ty</th><th>Ngày giao</th><th>Số suất</th><th>Lần tăng</th><th>Tiền đơn</th><th>Trạng thái</th><th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {today && orders.length === 0 && (
              <tr><td colSpan={9}>Không có đơn hàng phù hợp.</td></tr>
            )}
            {visibleOrders.map((order) => (
              <Fragment key={order.id}>
                <tr>
                  <td>{order.id}</td>
                  <td>{order.menuItem?.name}</td>
                  <td>{order.companyName}</td>
                  <td>{order.deliveryDate}</td>
                  <td>{order.quantity}</td>
                  <td>{order.modifyCount}</td>
                  <td>
                    {order.status === "DELIVERED" ? <DeliveryAmounts order={order} />
                      : money(order.baseAmount + order.addedAmount)}
                  </td>
                  <td>{STATUS_LABELS[order.status] || order.status}</td>
                  <td>
                    <div className="order-actions">
                      {today && order.status === "PENDING" && order.deliveryDate >= today && (
                        <button type="button" disabled={confirmingId !== null} onClick={() => handleConfirm(order.id)}>
                          {confirmingId === order.id ? "Đang xác nhận…" : "Xác nhận"}
                        </button>
                      )}
                      {order.status === "CONFIRMED" && order.deliveryDate === today && (
                        <button type="button" disabled={delivering}
                          onClick={() => setDeliveryForm({ id: order.id, value: "" })}>
                          Giao đơn
                        </button>
                      )}
                      {kitchenCutoffDate && order.deliveryDate > kitchenCutoffDate && order.modifyCount < 2 &&
                        (order.status === "PENDING" || order.status === "CONFIRMED") && (
                          <button type="button" disabled={changingQuantity}
                            onClick={() => setQuantityForm({ id: order.id, value: "" })}>
                            Tăng suất
                          </button>
                        )}
                      <button type="button" className="secondary" onClick={() => showHistory(order.id)}>Xem lịch sử</button>
                    </div>
                  </td>
                </tr>
                {deliveryForm?.id === order.id && (
                  <tr>
                    <td colSpan={9}>
                      <form className="order-actions" onSubmit={handleDeliver}>
                        <label>
                          Số phút trễ
                          <input type="number" min="0" step="1" placeholder="0" value={deliveryForm.value}
                            onChange={(event) => setDeliveryForm({ id: order.id, value: event.target.value })}
                            disabled={delivering} autoFocus />
                        </label>
                        <button type="submit" disabled={delivering}>Xác nhận giao</button>
                        <button type="button" className="secondary" disabled={delivering}
                          onClick={() => setDeliveryForm(null)}>Huỷ</button>
                      </form>
                    </td>
                  </tr>
                )}
                {quantityForm?.id === order.id && (
                  <tr>
                    <td colSpan={9}>
                      <form className="order-actions" onSubmit={handleChangeQuantity}>
                        <label>
                          Tổng số suất mới
                          <input type="number" min={order.quantity + 1} max={order.quantity + 30} step="1" required
                            value={quantityForm.value}
                            onChange={(event) => setQuantityForm({ id: order.id, value: event.target.value })}
                            disabled={changingQuantity} autoFocus />
                        </label>
                        <button type="submit" disabled={changingQuantity}>Lưu tăng suất</button>
                        <button type="button" className="secondary" disabled={changingQuantity}
                          onClick={() => setQuantityForm(null)}>Huỷ</button>
                      </form>
                    </td>
                  </tr>
                )}
                {orderHistory?.id === order.id && (
                  <tr>
                    <td colSpan={9}>
                      <div className="order-actions">
                        <strong>Lịch sử tăng suất đơn #{order.id}</strong>
                        <button type="button" className="secondary" onClick={closeHistory}>Đóng lịch sử</button>
                      </div>
                      {orderHistory.entries === null ? <p>Đang tải lịch sử…</p>
                        : orderHistory.entries.length === 0 ? <p>Chưa có bản ghi tăng suất.</p>
                          : (
                            <table aria-label={`Lịch sử tăng suất đơn #${order.id}`}>
                              <thead>
                                <tr><th>Ngày thực hiện</th><th>Suất cũ</th><th>Suất mới</th><th>Suất thêm</th><th>Phí</th></tr>
                              </thead>
                              <tbody>
                                {orderHistory.entries.map((entry) => (
                                  <tr key={entry.id}>
                                    <td>{entry.changedDate}</td><td>{entry.oldQuantity}</td><td>{entry.newQuantity}</td>
                                    <td>{entry.addedQuantity}</td><td>{money(entry.fee)}</td>
                                  </tr>
                                ))}
                              </tbody>
                            </table>
                          )}
                    </td>
                  </tr>
                )}
              </Fragment>
            ))}
          </tbody>
        </table>
        {orders.length > 0 && (
          <nav className="order-pagination" aria-label="Phân trang đơn hàng">
            <span role="status">
              Đơn {firstOrderIndex + 1}–{firstOrderIndex + visibleOrders.length} / {orders.length}
            </span>
            <div className="pagination-controls">
              <button type="button" disabled={orderPage === 1} onClick={() => setOrderPage(orderPage - 1)}>
                Trang trước
              </button>
              <span>Trang {orderPage} / {orderPageCount}</span>
              <button type="button" disabled={orderPage === orderPageCount} onClick={() => setOrderPage(orderPage + 1)}>
                Trang sau
              </button>
            </div>
          </nav>
        )}
      </div>
    </div>
  );
}
