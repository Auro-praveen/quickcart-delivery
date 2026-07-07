const CART_KEY = "quickcart_customer_cart";

function readCart() {
  try {
    return JSON.parse(localStorage.getItem(CART_KEY) || "[]");
  } catch {
    return [];
  }
}

function writeCart(items) {
  localStorage.setItem(CART_KEY, JSON.stringify(items));
  window.dispatchEvent(new CustomEvent("quickcart:cart", { detail: items }));
  return items;
}

function normalizeProduct(product) {
  return {
    id: product.id || product.sku,
    sku: product.sku || `SKU-${product.id}`,
    name: product.name,
    price: Number(product.price || 0),
    tag: product.tag || product.category || "Catalog",
  };
}

// STUDY NOTE - dynamic cart state:
// Cart contents are non-secret convenience data, so localStorage is acceptable
// for this demo. Auth refresh tokens are different and must not be stored here.
export const cartStore = {
  all: readCart,
  count: () => readCart().reduce((sum, item) => sum + item.quantity, 0),
  add(product) {
    const nextProduct = normalizeProduct(product);
    const items = readCart();
    const existing = items.find((item) => item.sku === nextProduct.sku);
    if (existing) {
      existing.quantity += 1;
      return writeCart(items);
    }
    return writeCart([...items, { ...nextProduct, quantity: 1 }]);
  },
  updateQuantity(sku, quantity) {
    const nextQuantity = Math.max(1, Number(quantity || 1));
    return writeCart(
      readCart().map((item) =>
        item.sku === sku ? { ...item, quantity: nextQuantity } : item,
      ),
    );
  },
  remove(sku) {
    return writeCart(readCart().filter((item) => item.sku !== sku));
  },
  clear() {
    return writeCart([]);
  },
  subscribe(callback) {
    const handler = () => callback(readCart());

    window.addEventListener("quickcart:cart", handler);
    window.addEventListener("storage", handler);

    return () => {
      window.removeEventListener("quickcart:cart", handler);
      window.removeEventListener("storage", handler);
    };
  },
};
