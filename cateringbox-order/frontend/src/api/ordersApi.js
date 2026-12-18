async function parseResponse(res) {
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.error || `Request failed (${res.status})`);
  }
  return data;
}

export async function fetchHealth() {
  return parseResponse(await fetch("/api/health"));
}

export async function fetchMenuItems() {
  return parseResponse(await fetch("/api/menu-items"));
}

export async function fetchOrders({ status = "", date = "" } = {}) {
  const params = new URLSearchParams();
  if (status) params.set("status", status);
  if (date) params.set("date", date);
  const query = params.toString();
  return parseResponse(await fetch(`/api/orders${query ? `?${query}` : ""}`));
}

export async function confirmOrder(id) {
  return parseResponse(await fetch(`/api/orders/${id}/confirm`, { method: "POST" }));
}

export async function changeQuantity(id, newQuantity) {
  return parseResponse(
    await fetch(`/api/orders/${id}/quantity`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ newQuantity }),
    })
  );
}

export async function fetchOrderHistory(id) {
  return parseResponse(await fetch(`/api/orders/${id}/history`));
}

export async function deliverOrder(id, lateMinutes) {
  return parseResponse(
    await fetch(`/api/orders/${id}/deliver`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ lateMinutes }),
    })
  );
}

export async function fetchDailyReport(date) {
  const query = new URLSearchParams({ date });
  return parseResponse(await fetch(`/api/reports/daily?${query}`));
}

export async function createOrder(payload) {
  return parseResponse(
    await fetch("/api/orders", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    })
  );
}
