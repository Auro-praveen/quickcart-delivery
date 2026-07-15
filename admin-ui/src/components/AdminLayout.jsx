import { Link, NavLink, useNavigate } from "react-router-dom";
import {
  Activity,
  Bell,
  CreditCard,
  Database,
  Package,
  Radio,
  Shield,
  ShoppingBag,
  Truck,
  Users,
} from "lucide-react";
import { allowedForCurrentUser, currentUser, logout } from "../lib/auth.js";

const navItems = [
  {
    to: "/dashboard",
    label: "Dashboard",
    icon: Activity,
    roles: ["ADMIN", "STORE_MANAGER", "SUPPORT"],
  },
  { to: "/users", label: "Users", icon: Users, roles: ["ADMIN"] },
  {
    to: "/products",
    label: "Products",
    icon: Package,
    roles: ["ADMIN", "STORE_MANAGER"],
  },
  {
    to: "/orders",
    label: "Orders",
    icon: ShoppingBag,
    roles: ["ADMIN", "STORE_MANAGER", "SUPPORT"],
  },
  {
    to: "/payments",
    label: "Payments",
    icon: CreditCard,
    roles: ["ADMIN", "SUPPORT"],
  },
  {
    to: "/delivery",
    label: "Delivery",
    icon: Truck,
    roles: ["ADMIN", "STORE_MANAGER", "SUPPORT", "DELIVERY_AGENT"],
  },
  {
    to: "/notifications",
    label: "Notifications",
    icon: Bell,
    roles: ["ADMIN", "SUPPORT"],
  },
  { to: "/audit", label: "Audit Logs", icon: Shield, roles: ["ADMIN"] },
  { to: "/events", label: "Kafka Monitor", icon: Radio, roles: ["ADMIN"] },
  { to: "/redis", label: "Redis Monitor", icon: Database, roles: ["ADMIN"] },
];

export default function AdminLayout({ title, eyebrow, children }) {
  const user = currentUser();
  const visibleNavItems = allowedForCurrentUser(navItems);
  const navigate = useNavigate();

  async function handleLogout() {
    await logout();
    navigate("/login", { replace: true });
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Link className="brand" to="/dashboard">
          <span>QC</span>
          <div>
            <strong>QuickCart</strong>
            <small>Enterprise Admin</small>
          </div>
        </Link>
        <nav>
          {visibleNavItems.map((item) => (
            <NavLink key={item.to} to={item.to}>
              <item.icon size={18} />
              {item.label}
            </NavLink>
          ))}
        </nav>
        <button className="ghost-button" onClick={handleLogout}>
          Logout
        </button>
      </aside>
      <main className="workspace">
        <header className="topbar">
          <div>
            <span>{eyebrow}</span>
            <h1>{title}</h1>
          </div>
          <div className="user-chip">
            <strong>{user?.name || "Admin"}</strong>
            <small>{user?.roles?.join(", ")}</small>
          </div>
        </header>
        {children}
      </main>
    </div>
  );
}
