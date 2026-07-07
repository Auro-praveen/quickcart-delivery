import { Search, SlidersHorizontal } from "lucide-react";
import { useEffect, useMemo, useState } from "react";
import CustomerLayout from "../components/CustomerLayout.jsx";
import { fetchProducts } from "../lib/api.js";
import { cartStore } from "../lib/cart.js";

function asArray(value) {
  if (Array.isArray(value)) return value;
  if (Array.isArray(value?.content)) return value.content;
  if (Array.isArray(value?.items)) return value.items;
  if (Array.isArray(value?.products)) return value.products;
  return [];
}

export default function Home() {
  const [products, setProducts] = useState([]);
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState("All");
  const [cartCount, setCartCount] = useState(cartStore.count());
  const [status, setStatus] = useState("Loading catalog from catalog-service.");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const unsubscribe = cartStore.subscribe(() => setCartCount(cartStore.count()));
    setLoading(true);
    fetchProducts()
      .then((items) => {
        const nextProducts = asArray(items);
        setProducts(
          nextProducts.map((item) => ({
            ...item,
            tag: item.tag || "Catalog",
            stock: item.stock || "Available",
          })),
        );
        setStatus(nextProducts.length ? "Catalog loaded from catalog-service." : "No active products available yet.");
      })
      .catch((error) => {
        setProducts([]);
        setStatus(error.message || "Unable to load catalog-service products.");
      })
      .finally(() => setLoading(false));
    return unsubscribe;
  }, []);

  const categories = useMemo(() => [
    "All",
    ...new Set(products.map((product) => product.category || product.tag || "Catalog")),
  ], [products]);

  const visibleProducts = useMemo(() => products.filter((product) => {
    const productCategory = product.category || product.tag || "Catalog";
    const matchesCategory = category === "All" || productCategory === category;
    const term = query.trim().toLowerCase();
    const matchesQuery = !term || [product.name, product.sku, product.description, productCategory]
      .filter(Boolean)
      .some((value) => String(value).toLowerCase().includes(term));
    return matchesCategory && matchesQuery;
  }), [category, products, query]);

  function addToCart(product) {
    cartStore.add(product);
    setStatus(`${product.name} added to cart. Cart now has ${cartStore.count()} item(s).`);
  }

  return (
    <CustomerLayout title="Shop Products">
      <section className="shop-toolbar">
        <label className="search">
          <Search size={18} />
          <input
            value={query}
            onChange={(event) => setQuery(event.target.value)}
            placeholder="Search products, SKU, category"
          />
        </label>
        <label className="filter-control">
          <SlidersHorizontal size={18} />
          <select value={category} onChange={(event) => setCategory(event.target.value)}>
            {categories.map((item) => <option key={item} value={item}>{item}</option>)}
          </select>
        </label>
      </section>
      <div className="service-note">{loading ? "Loading catalog..." : status} Cart items: {cartCount}</div>
      <section className="product-grid">
        {visibleProducts.map((product) => (
          <article className="product-card" key={product.sku || product.id}>
            <div className="product-art">
              {product.name.slice(0, 2).toUpperCase()}
            </div>
            <span>{product.category || product.tag}</span>
            <h2>{product.name}</h2>
            <p>{product.stock || product.description || "Available"}</p>
            <div className="product-footer">
              <strong>Rs {product.price}</strong>
              <button onClick={() => addToCart(product)}>Add</button>
            </div>
          </article>
        ))}
      </section>
      {!loading && !visibleProducts.length && <section className="panel empty-state">{products.length ? "No products match the current search." : "No products loaded from catalog-service."}</section>}
    </CustomerLayout>
  );
}
