import { useEffect, useState } from "react";
import AdminLayout from "../components/AdminLayout.jsx";
import { secureApi } from "../lib/secureApi.js";

function asArray(value) {
  if (Array.isArray(value)) return value;
  if (Array.isArray(value?.content)) return value.content;
  if (Array.isArray(value?.items)) return value.items;
  if (Array.isArray(value?.rows)) return value.rows;
  return [];
}

export default function MonitorPage({ type }) {
  const isRedis = type === "redis";
  const [auditRows, setAuditRows] = useState([]);
  const [status, setStatus] = useState("Loading live gateway audit data.");

  useEffect(() => {
    let mounted = true;
    secureApi("/gateway/audit")
      .then((rows) => {
        if (!mounted) return;
        setAuditRows(asArray(rows));
        setStatus("Loaded live gateway audit rows.");
      })
      .catch(() => {
        if (mounted) setStatus("Gateway audit data is not available yet.");
      });
    return () => {
      mounted = false;
    };
  }, [type]);

  const liveEvents = auditRows
    .slice(-8)
    .reverse()
    .map((row) => ({
      time: row.createdAt
        ? new Date(row.createdAt).toLocaleTimeString([], {
            hour: "2-digit",
            minute: "2-digit",
          })
        : String(row.statusCode),
      type: `${row.method} ${row.serviceName}`,
      detail: `${row.path} -> ${row.statusCode} in ${row.durationMs}ms`,
    }));

  const redisMetrics = [
    {
      label: "Refresh/Auth Requests",
      value: auditRows.filter((row) => row.path?.includes("/auth/")).length,
    },
    { label: "Blacklisted JWT Checks", value: "Gateway filter" },
    { label: "Cache Owner", value: "catalog-service" },
  ];
  const kafkaMetrics = [
    {
      label: "Order API Calls",
      value: auditRows.filter((row) => row.serviceName === "orders").length,
    },
    {
      label: "Payment API Calls",
      value: auditRows.filter((row) => row.serviceName === "payments").length,
    },
    { label: "Consumers", value: "7 services" },
  ];

  return (
    <AdminLayout
      title={isRedis ? "Redis Monitor" : "Kafka Monitor"}
      eyebrow="Platform telemetry"
    >
      <div className="service-note">{status}</div>
      <section className="metric-grid">
        {(isRedis ? redisMetrics : kafkaMetrics).map((item) => (
          <article className="panel metric" key={item.label}>
            <span>{item.label}</span>
            <strong>{item.value}</strong>
          </article>
        ))}
      </section>
      <section className="panel">
        <h2>{isRedis ? "Key Spaces" : "Recent Events"}</h2>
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
            <div className="empty-state">No live audit events yet.</div>
          )}
        </div>
      </section>
    </AdminLayout>
  );
}
