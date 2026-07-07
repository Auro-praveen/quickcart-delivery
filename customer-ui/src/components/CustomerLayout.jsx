import { Bell, Package, ShoppingCart, Store, User } from "lucide-react";
import { useEffect, useState } from "react";
import { Link, NavLink, useNavigate } from "react-router-dom";
import { currentUser, logout } from "../lib/auth.js";
import { cartStore } from "../lib/cart.js";

const navItems = [
  { to: "/home", label: "Shop", icon: Store },
  { to: "/cart", label: "Cart", icon: ShoppingCart },
  { to: "/orders", label: "Orders", icon: Package },
  { to: "/notifications", label: "Notifications", icon: Bell },
  { to: "/profile", label: "Profile", icon: User },
];

export default function CustomerLayout({ title, children }) {
  const user = currentUser();
  const navigate = useNavigate();
  const [cartCount, setCartCount] = useState(cartStore.count());

  useEffect(() => cartStore.subscribe(() => setCartCount(cartStore.count())), []);

  async function handleLogout() {
    await logout();
    navigate("/login", { replace: true });
  }

  return (
    <div className="shop-shell">
      <aside className="sidebar">
        <Link className="brand" to="/home"><span>Q</span><strong>QuickCart</strong></Link>
        <nav>
          {navItems.map((item) => (
            <NavLink key={item.to} to={item.to}>
              <item.icon size={18} />
              {item.label}
              {item.to === "/cart" && cartCount > 0 && <span className="nav-badge">{cartCount}</span>}
            </NavLink>
          ))}
        </nav>
        <button className="ghost-button" onClick={handleLogout}>Logout</button>
      </aside>
      <main className="shop-workspace">
        <header className="topbar">
          <div>
            <span>Welcome back, {user?.name || "Customer"}</span>
            <h1>{title}</h1>
          </div>
          <div className="delivery-chip">Delivering to Home</div>
        </header>
        {children}
      </main>
    </div>
  );
}
