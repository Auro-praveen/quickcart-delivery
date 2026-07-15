import { useEffect, useMemo, useState } from "react";
import {
  Area,
  AreaChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import AdminLayout from "../components/AdminLayout.jsx";
import { currentUser } from "../lib/auth.js";
import { secureApi } from "../lib/secureApi.js";

function asArray(value) {
  if (Array.isArray(value)) return value;
  if (Array.isArray(value?.content)) return value.content;
  if (Array.isArray(value?.items)) return value.items;
  return [];
}

function revenueByHour(payments) {
  const successfulPayments = payments.filter(
    (payment) => payment.status === "SUCCESS",
  );
  const totals = successfulPayments.reduce((acc, payment) => {
    const dateValue = payment.updatedAt || payment.createdAt;
    const hour = dateValue
      ? new Date(dateValue).getHours().toString().padStart(2, "0")
      : "NA";
    acc[hour] = (acc[hour] || 0) + Number(payment.amount || 0);
    return acc;
  }, {});
  return Object.entries(totals)
    .sort(([left], [right]) => left.localeCompare(right))
    .map(([hour, value]) => ({ hour, value }));
}

function formatTime(value) {
  if (!value) return "Now";
  const date = new Date(value);
  return Number.isNaN(date.getTime())
    ? "Now"
    : date.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
}

export default function Dashboard() {
  const roles = currentUser()?.roles || [];
  const canViewInventory =
    roles.includes("ADMIN") || roles.includes("STORE_MANAGER");
  const canViewPayments = roles.includes("ADMIN") || roles.includes("SUPPORT");
  const [orders, setOrders] = useState([]);
  const [inventory, setInventory] = useState([]);
  const [payments, setPayments] = useState([]);
  const [orderMetrics, setOrderMetrics] = useState(null);
  const [lastUpdated, setLastUpdated] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let mounted = true;
    async function loadDashboard() {
      const results = await Promise.allSettled([
        secureApi("/orders"),
        canViewInventory ? secureApi("/inventory") : Promise.resolve([]),
        canViewPayments ? secureApi("/payments") : Promise.resolve([]),
        secureApi("/orders/dashboard"),
      ]);
      if (!mounted) return;
      const [ordersResult, inventoryResult, paymentsResult, metricsResult] =
        results;
      setOrders(
        ordersResult.status === "fulfilled" ? asArray(ordersResult.value) : [],
      );
      setInventory(
        inventoryResult.status === "fulfilled"
          ? asArray(inventoryResult.value)
          : [],
      );
      setPayments(
        paymentsResult.status === "fulfilled"
          ? asArray(paymentsResult.value)
          : [],
      );
      setOrderMetrics(
        metricsResult.status === "fulfilled" ? metricsResult.value : null,
      );
      setError(
        results
          .filter((result) => result.status === "rejected")
          .map((result) => result.reason?.message)
          .filter(Boolean)
          .join(" "),
      );
      setLastUpdated(new Date());
    }
    loadDashboard();
    const timer = window.setInterval(loadDashboard, 8000);
    return () => {
      mounted = false;
      window.clearInterval(timer);
    };
  }, [canViewInventory, canViewPayments]);

  const liveMetrics = useMemo(
    () => [
      {
        label: "Orders Today",
        value: orderMetrics?.ordersToday ?? orders.length,
        note: `${orderMetrics?.pendingPayments ?? payments.filter((payment) => payment.status === "PENDING").length} awaiting payment`,
      },
      {
        label: "Revenue",
        value: `Rs ${Number(orderMetrics?.revenue || payments.filter((payment) => payment.status === "SUCCESS").reduce((sum, payment) => sum + Number(payment.amount || 0), 0)).toLocaleString("en-IN")}`,
        note: "From successful payments",
      },
      {
        label: "Failed Payments",
        value: payments.filter((payment) => payment.status === "FAILED").length,
        note: "Support follow-up required",
      },
      {
        label: "Low Stock",
        value: inventory.filter((item) => item.lowStock).length,
        note: "Inventory at or below reorder level",
      },
    ],
    [inventory, orderMetrics, orders.length, payments],
  );

  const visibleMetrics = liveMetrics.filter((metric) => {
    if (metric.label === "Revenue")
      return roles.includes("ADMIN") || roles.includes("STORE_MANAGER");
    if (metric.label === "Failed Payments")
      return roles.includes("ADMIN") || roles.includes("SUPPORT");
    return true;
  });
  const canSeeRevenue =
    roles.includes("ADMIN") || roles.includes("STORE_MANAGER");
  const canSeeEvents = roles.includes("ADMIN");
  const liveEvents = orders.slice(0, 4).map((order) => ({
    time: formatTime(order.updatedAt || order.createdAt),
    type: order.status,
    detail: `${order.id} for ${order.customerName} totals Rs ${Number(order.totalAmount || 0).toLocaleString("en-IN")}`,
  }));
  const revenue = revenueByHour(payments);

  return (
    <AdminLayout title="Operations Dashboard" eyebrow="Live business controls">
      {lastUpdated && (
        <div className="refresh-line">
          Auto updated {lastUpdated.toLocaleTimeString()}
        </div>
      )}
      {error && <div className="error">{error}</div>}
      <section className="metric-grid">
        {visibleMetrics.map((metric) => (
          <article className="panel metric" key={metric.label}>
            <span>{metric.label}</span>
            <strong>{metric.value}</strong>
            <small>{metric.note}</small>
          </article>
        ))}
      </section>
      <section className="content-grid">
        {canSeeRevenue && (
          <article className="panel span-2 chart-panel">
            <h2>Revenue Flow</h2>
            {revenue.length ? (
              <ResponsiveContainer width="100%" height={240}>
                <AreaChart data={revenue}>
                  <XAxis dataKey="hour" stroke="#6b7280" />
                  <YAxis stroke="#6b7280" />
                  <Tooltip />
                  <Area
                    type="monotone"
                    dataKey="value"
                    stroke="#0f766e"
                    fill="#99f6e4"
                  />
                </AreaChart>
              </ResponsiveContainer>
            ) : (
              <div className="empty-state">No successful payment data yet.</div>
            )}
          </article>
        )}
        {canSeeEvents && (
          <article className="panel">
            <h2>Kafka Events</h2>
            <div className="event-list">
              {liveEvents.map((event) => (
                <div className="event-row" key={event.time + event.type}>
                  <time>{event.time}</time>
                  <div>
                    <strong>{event.type}</strong>
                    <span>{event.detail}</span>
                  </div>
                </div>
              ))}
              {!liveEvents.length && (
                <div className="empty-state">No live order events yet.</div>
              )}
            </div>
          </article>
        )}
      </section>
    </AdminLayout>
  );
}
