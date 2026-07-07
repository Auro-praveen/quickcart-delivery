import { Minus, Plus, Trash2 } from "lucide-react";
import { useEffect, useState } from "react";
import CustomerLayout from "../components/CustomerLayout.jsx";
import { createOrder } from "../lib/api.js";
import { currentUser } from "../lib/auth.js";
import { cartStore } from "../lib/cart.js";

export default function Cart() {
  const [cartItems, setCartItems] = useState(cartStore.all());
  const [status, setStatus] = useState("");
  const [loading, setLoading] = useState(false);
  const subtotal = cartItems.reduce(
    (sum, item) => sum + item.price * item.quantity,
    0,
  );
  const delivery = cartItems.length ? 49 : 0;

  useEffect(() => cartStore.subscribe(setCartItems), []);

  function updateQuantity(sku, quantity) {
    setCartItems(cartStore.updateQuantity(sku, quantity));
  }

  function removeItem(sku) {
    setCartItems(cartStore.remove(sku));
  }

  async function placeOrder() {
    if (!cartItems.length) {
      setStatus("Add products to the cart before checkout.");
      return;
    }
    setLoading(true);
    setStatus("");
    try {
      const user = currentUser();
      if (!user?.id || !user?.name) {
        throw new Error("Login again before placing an order.");
      }
      const result = await createOrder({
        customerId: user.id,
        customerName: user.name,
        tenantId: user.tenantId || "quickcart",
        items: cartItems.map((item) => ({
          sku: item.sku || `SKU-${item.id}`,
          productName: item.name,
          quantity: item.quantity,
          unitPrice: item.price,
        })),
      });
      setStatus(`Order ${result.id} created with status ${result.status}.`);
      setCartItems(cartStore.clear());
    } catch (error) {
      setStatus(error.message || "Unable to create order.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <CustomerLayout title="Cart">
      <section className="cart-layout">

        <div className="panel">
          {cartItems.length === 0 && (
            <div className="empty-state">
              Your cart is empty. Add products from the shop page.
            </div>
          )}
          {cartItems.map((item) => (
            <div className="line-item" key={item.id}>
              <div>
                <strong>{item.name}</strong>
                <span>{item.sku}</span>
              </div>
              <div className="quantity-control">
                <button
                  type="button"
                  onClick={() => updateQuantity(item.sku, item.quantity - 1)}
                >
                  <Minus size={16} />
                </button>
                <input
                  value={item.quantity}
                  min="1"
                  type="number"
                  onChange={(event) =>
                    updateQuantity(item.sku, event.target.value)
                  }
                />
                <button
                  type="button"
                  onClick={() => updateQuantity(item.sku, item.quantity + 1)}
                >
                  <Plus size={16} />
                </button>
              </div>
              <b>Rs {item.price * item.quantity}</b>
              <button
                className="danger-button"
                type="button"
                onClick={() => removeItem(item.sku)}
              >
                <Trash2 size={16} />
              </button>
            </div>
          ))}
        </div>

        <aside className="panel summary">
          <h2>Order Summary</h2>
          <div>
            <span>Subtotal</span>
            <strong>Rs {subtotal}</strong>
          </div>
          <div>
            <span>Delivery</span>
            <strong>Rs {delivery}</strong>
          </div>
          <div>
            <span>Total</span>
            <strong>Rs {subtotal + delivery}</strong>
          </div>
          <button onClick={placeOrder} disabled={loading || !cartItems.length}>
            {loading ? "Placing..." : "Place Order"}
          </button>
          {status && <p className="service-note">{status}</p>}
        </aside>
        
      </section>
    </CustomerLayout>
  );
}
