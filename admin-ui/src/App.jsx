import { Navigate, Route, Routes } from "react-router-dom";
import ProtectedRoute from "./components/ProtectedRoute.jsx";
import Login from "./pages/Login.jsx";
import Dashboard from "./pages/Dashboard.jsx";
import TablePage from "./pages/TablePage.jsx";
import MonitorPage from "./pages/MonitorPage.jsx";
import UserManagement from "./pages/UserManagement.jsx";
import ProductManagement from "./pages/ProductManagement.jsx";
import { secureApi } from "./lib/secureApi.js";
import TestHooks from "./react-features/TestHooks.jsx";

const orderActions = (order, reload, setError) => (
  <button
    className="danger-button"
    onClick={async () => {
      try {
        await secureApi(`/orders/${order.id}`, { method: "DELETE" });
        await reload();
      } catch (error) {
        setError(error.message);
      }
    }}
  >
    Cancel
  </button>
);

const paymentActions = (payment, reload, setError) => (
  <>
    <button
      onClick={async () => {
        try {
          await secureApi(`/payments/orders/${payment.orderId}/success`, {
            method: "POST",
          });
          await reload();
        } catch (error) {
          setError(error.message);
        }
      }}
    >
      Success
    </button>
    <button
      className="danger-button"
      onClick={async () => {
        try {
          await secureApi(`/payments/orders/${payment.orderId}/failed`, {
            method: "POST",
          });
          await reload();
        } catch (error) {
          setError(error.message);
        }
      }}
    >
      Fail
    </button>
  </>
);

const deliveryActions = (delivery, reload, setError) => (
  <select
    defaultValue={delivery.status}
    onChange={async (event) => {
      try {
        await secureApi(`/delivery/assignments/${delivery.id}/status`, {
          method: "PATCH",
          body: JSON.stringify({ status: event.target.value }),
        });
        await reload();
      } catch (error) {
        setError(error.message);
      }
    }}
  >
    <option value="ASSIGNED">ASSIGNED</option>
    <option value="PICKED_UP">PICKED_UP</option>
    <option value="DELIVERED">DELIVERED</option>
  </select>
);

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route
        path="/dashboard"
        element={
          <ProtectedRoute roles={["ADMIN", "STORE_MANAGER", "SUPPORT"]}>
            <Dashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/users"
        element={
          <ProtectedRoute roles={["ADMIN"]}>
            <UserManagement />
          </ProtectedRoute>
        }
      />
      <Route
        path="/products"
        element={
          <ProtectedRoute roles={["ADMIN", "STORE_MANAGER"]}>
            <ProductManagement />
          </ProtectedRoute>
        }
      />
      <Route
        path="/orders"
        element={
          <ProtectedRoute roles={["ADMIN", "STORE_MANAGER", "SUPPORT"]}>
            <TablePage
              title="Orders"
              eyebrow="Fulfillment queue"
              columns={["Order", "Customer", "Total", "Status"]}
              endpoint="/orders"
              mapRows={(rows) =>
                rows.map((order) => ({
                  id: order.id,
                  customer: order.customerName,
                  total: `Rs ${order.totalAmount}`,
                  status: order.status,
                }))
              }
              rowActions={orderActions}
            />
          </ProtectedRoute>
        }
      />
      <Route
        path="/payments"
        element={
          <ProtectedRoute roles={["ADMIN", "SUPPORT"]}>
            <TablePage
              title="Payments"
              eyebrow="Payment operations"
              columns={["Payment", "Order", "Customer", "Amount", "Status"]}
              endpoint="/payments"
              mapRows={(rows) =>
                rows.map((payment) => ({
                  id: payment.id,
                  orderId: payment.orderId,
                  customerId: payment.customerId,
                  amount: `Rs ${payment.amount}`,
                  status: payment.status,
                }))
              }
              rowActions={paymentActions}
            />
          </ProtectedRoute>
        }
      />
      <Route
        path="/delivery"
        element={
          <ProtectedRoute
            roles={["ADMIN", "STORE_MANAGER", "SUPPORT", "DELIVERY_AGENT"]}
          >
            <TablePage
              title="Delivery"
              eyebrow="Delivery assignments"
              columns={["Delivery", "Order", "Agent", "Contact", "Status"]}
              endpoint="/delivery/assignments"
              mapRows={(rows) =>
                rows.map((delivery) => ({
                  id: delivery.id,
                  orderId: delivery.orderId,
                  agent: delivery.agentName,
                  contact: delivery.agentContactNumber,
                  status: delivery.status,
                }))
              }
              rowActions={deliveryActions}
            />
          </ProtectedRoute>
        }
      />
      <Route
        path="/notifications"
        element={
          <ProtectedRoute roles={["ADMIN", "SUPPORT"]}>
            <TablePage
              title="Notifications"
              eyebrow="Customer messaging"
              columns={[
                "Notification",
                "Order",
                "Customer",
                "Channel",
                "Status",
              ]}
              endpoint="/notifications"
              mapRows={(rows) =>
                rows.map((notification) => ({
                  id: notification.id,
                  orderId: notification.orderId,
                  customerId: notification.customerId,
                  channel: notification.channel,
                  status: notification.status,
                }))
              }
            />
          </ProtectedRoute>
        }
      />
      <Route
        path="/audit"
        element={
          <ProtectedRoute roles={["ADMIN"]}>
            <TablePage
              title="Audit Logs"
              eyebrow="Immutable security trail"
              columns={["Service", "Method", "Path", "Status"]}
              endpoint="/gateway/audit"
              mapRows={(rows) =>
                rows.map((entry) => ({
                  service: entry.serviceName,
                  method: entry.method,
                  path: entry.path,
                  status: entry.statusCode,
                }))
              }
            />
          </ProtectedRoute>
        }
      />
      <Route
        path="/events"
        element={
          <ProtectedRoute roles={["ADMIN"]}>
            <MonitorPage type="kafka" />
          </ProtectedRoute>
        }
      />
      <Route
        path="/redis"
        element={
          <ProtectedRoute roles={["ADMIN"]}>
            <MonitorPage type="redis" />
          </ProtectedRoute>
        }
      />
      <Route path="/test" element={<TestHooks />} />
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
}
