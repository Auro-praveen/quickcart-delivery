import { Navigate, Route, Routes } from "react-router-dom";
import ProtectedRoute from "./components/ProtectedRoute.jsx";
import Login from "./pages/Login.jsx";
import Home from "./pages/Home.jsx";
import Cart from "./pages/Cart.jsx";
import Orders from "./pages/Orders.jsx";
import SimplePage from "./pages/SimplePage.jsx";

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route
        path="/home"
        element={
          <ProtectedRoute roles={["CUSTOMER"]}>
            <Home />
          </ProtectedRoute>
        }
      />
      <Route
        path="/cart"
        element={
          <ProtectedRoute roles={["CUSTOMER"]}>
            <Cart />
          </ProtectedRoute>
        }
      />
      <Route
        path="/orders"
        element={
          <ProtectedRoute roles={["CUSTOMER"]}>
            <Orders />
          </ProtectedRoute>
        }
      />
      <Route
        path="/notifications"
        element={
          <ProtectedRoute roles={["CUSTOMER"]}>
            <SimplePage title="Notifications">
              <h2>Delivery and order updates</h2>
              <p>
                Notifications from notification-service will appear here after
                it consumes Kafka order/payment/delivery events.
              </p>
            </SimplePage>
          </ProtectedRoute>
        }
      />
      <Route
        path="/profile"
        element={
          <ProtectedRoute roles={["CUSTOMER"]}>
            <SimplePage title="Profile & Addresses">
              <h2>Account Details</h2>
              <p>
                user-service owns profile, address book, and communication
                preferences for this screen.
              </p>
            </SimplePage>
          </ProtectedRoute>
        }
      />
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
}
