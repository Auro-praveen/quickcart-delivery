import { useEffect, useState } from "react";
import CustomerLayout from "../components/CustomerLayout.jsx";
import { cancelOrder, fetchOrders } from "../lib/api.js";

function asArray(value) {
  if (Array.isArray(value)) return value;
  if (Array.isArray(value?.content)) return value.content;
  if (Array.isArray(value?.items)) return value.items;
  if (Array.isArray(value?.orders)) return value.orders;
  return [];
}

export default function Orders() {
  const [orders, setOrders] = useState([]);
  const [status, setStatus] = useState("Loading orders from order-service.");
  const [loading, setLoading] = useState(false);

  async function loadOrders() {
    setLoading(true);
    try {
      const data = await fetchOrders();
      const nextOrders = asArray(data);
      setOrders(nextOrders);
      setStatus(nextOrders.length ? "Orders loaded from order-service." : "No orders found for this environment yet.");
    } catch (error) {
      setOrders([]);
      setStatus(error.message || "Unable to load orders from order-service.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadOrders();
  }, []);

  async function cancel(id) {
    try {
      await cancelOrder(id);
      await loadOrders();
      setStatus(`${id} cancelled.`);
    } catch (error) {
      setStatus(error.message || "Unable to cancel order.");
    }
  }

  const visibleOrders = asArray(orders);

  return (
    <CustomerLayout title="My Orders">
      <div className="service-note">{loading ? "Loading orders..." : status}</div>
      <section className="panel">
        {visibleOrders.map((order) => (
          <div className="order-row" key={order.id}>
            <div>
              <strong>{order.id}</strong>
              <span>{order.title || `${order.customerName || "Customer"} - Rs ${order.totalAmount || 0}`}</span>
            </div>
            <div>
              <b>{order.status || order.state}</b>
              <span>{order.eta || (order.createdAt ? new Date(order.createdAt).toLocaleString() : "Latest update")}</span>
            </div>
            {order.id?.startsWith("ord-") && !["CANCELLED", "DELIVERED"].includes(order.status) && (
              <button className="danger-button" onClick={() => cancel(order.id)}>Cancel</button>
            )}
          </div>
        ))}
        {!visibleOrders.length && <div className="empty-state">No orders yet. Place an order from the cart.</div>}
      </section>
    </CustomerLayout>
  );
}
