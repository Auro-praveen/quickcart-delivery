import { RefreshCw } from "lucide-react";
import { useCallback, useEffect, useState } from "react";
import AdminLayout from "../components/AdminLayout.jsx";
import { secureApi } from "../lib/secureApi.js";

function asArray(value) {
  if (Array.isArray(value)) return value;
  if (Array.isArray(value?.content)) return value.content;
  if (Array.isArray(value?.items)) return value.items;
  if (Array.isArray(value?.rows)) return value.rows;
  return [];
}

export default function TablePage({
  title,
  eyebrow,
  columns,
  rows = [],
  actionLabel,
  endpoint,
  mapRows,
  rowActions,
}) {
  const [liveRows, setLiveRows] = useState(asArray(rows));
  const [loading, setLoading] = useState(Boolean(endpoint));
  const [error, setError] = useState("");

  const loadRows = useCallback(async () => {
    if (!endpoint) return;
    setLoading(true);
    setError("");
    try {
      const data = await secureApi(endpoint);
      const nextRows = asArray(data);
      setLiveRows(mapRows ? asArray(mapRows(nextRows)) : nextRows);
    } catch (err) {
      setError(err.message);
      setLiveRows([]);
    } finally {
      setLoading(false);
    }
  }, [endpoint, mapRows]);

  useEffect(() => {
    if (!endpoint) return;
    let mounted = true;
    const guardedLoad = async () => {
      if (mounted) await loadRows();
    };
    loadRows();
    const timer = window.setInterval(guardedLoad, 8000);
    return () => {
      mounted = false;
      window.clearInterval(timer);
    };
  }, [endpoint, loadRows]);

  return (
    <AdminLayout title={title} eyebrow={eyebrow}>
      <section className="panel table-panel">
        <div className="panel-heading">
          <h2>{title}</h2>
          <div className="toolbar-actions">
            {endpoint && (
              <button
                className="icon-action"
                onClick={loadRows}
                disabled={loading}
              >
                <RefreshCw size={16} />
              </button>
            )}
            {actionLabel && <button>{actionLabel}</button>}
          </div>
        </div>
        {loading && <p>Loading latest records...</p>}
        {error && <div className="error">{error}</div>}
        <table>
          <thead>
            <tr>
              {columns.map((column) => (
                <th key={column}>{column}</th>
              ))}
              {rowActions && <th>Actions</th>}
            </tr>
          </thead>
          <tbody>
            {asArray(liveRows).map((row, index) => (
              <tr key={index}>
                {Object.values(row).map((value, cell) => (
                  <td key={cell}>{value}</td>
                ))}
                {rowActions && (
                  <td>
                    <div className="row-actions">
                      {rowActions(row, loadRows, setError)}
                    </div>
                  </td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
        {!loading && !asArray(liveRows).length && (
          <div className="empty-state">No records available.</div>
        )}
      </section>
    </AdminLayout>
  );
}
