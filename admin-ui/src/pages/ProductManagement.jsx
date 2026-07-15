import { useEffect, useState } from "react";
import AdminLayout from "../components/AdminLayout.jsx";
import { secureApi } from "../lib/secureApi.js";

const emptyProduct = {
  sku: "",
  name: "",
  price: "",
  category: "",
  description: "",
  active: true,
};

function asArray(value) {
  if (Array.isArray(value)) return value;
  if (Array.isArray(value?.content)) return value.content;
  if (Array.isArray(value?.items)) return value.items;
  if (Array.isArray(value?.products)) return value.products;
  return [];
}

export default function ProductManagement() {
  const [products, setProducts] = useState([]);
  const [form, setForm] = useState(emptyProduct);
  const [status, setStatus] = useState("");
  const [loading, setLoading] = useState(false);
  const [editingSku, setEditingSku] = useState("");

  async function loadProducts() {
    setLoading(true);
    setStatus("");
    try {
      setProducts(asArray(await secureApi("/catalog/products")));
    } catch (error) {
      setStatus(error.message);
      setProducts([]);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadProducts();
  }, []);

  function editProduct(product) {
    setEditingSku(product.sku);
    setForm({
      sku: product.sku,
      name: product.name,
      price: product.price,
      category: product.category || "",
      description: product.description || "",
      active: product.active,
    });
  }

  async function saveProduct(event) {
    event.preventDefault();
    setStatus("");
    try {
      const isEditing = Boolean(editingSku);
      await secureApi(
        isEditing ? `/catalog/products/${editingSku}` : "/catalog/products",
        {
          method: isEditing ? "PUT" : "POST",
          body: JSON.stringify({
            sku: form.sku,
            name: form.name,
            price: Number(form.price),
            category: form.category,
            description: form.description,
            active: form.active,
          }),
        },
      );
      setForm(emptyProduct);
      setEditingSku("");
      await loadProducts();
      setStatus(
        "Product saved and catalog cache invalidated by catalog-service.",
      );
    } catch (error) {
      setStatus(error.message);
    }
  }

  async function deactivate(sku) {
    try {
      await secureApi(`/catalog/products/${sku}/deactivate`, {
        method: "PATCH",
      });
      await loadProducts();
      setStatus(`${sku} deactivated.`);
    } catch (error) {
      setStatus(error.message);
    }
  }

  async function activate(sku) {
    try {
      await secureApi(`/catalog/products/${sku}/activate`, { method: "PATCH" });
      await loadProducts();
      setStatus(`${sku} activated.`);
    } catch (error) {
      setStatus(error.message);
    }
  }

  async function deleteProduct(sku) {
    try {
      await secureApi(`/catalog/products/${sku}`, { method: "DELETE" });
      await loadProducts();
      if (editingSku === sku) {
        setEditingSku("");
        setForm(emptyProduct);
      }
      setStatus(`${sku} deleted.`);
    } catch (error) {
      setStatus(error.message);
    }
  }

  return (
    <AdminLayout title="Products" eyebrow="Catalog service">
      <section className="content-grid">
        <form className="panel form-panel" onSubmit={saveProduct}>
          <h2>{editingSku ? "Update Product" : "Create Product"}</h2>
          <label>
            SKU
            <input
              required
              disabled={Boolean(editingSku)}
              value={form.sku}
              onChange={(event) =>
                setForm({ ...form, sku: event.target.value })
              }
            />
          </label>
          <label>
            Name
            <input
              required
              value={form.name}
              onChange={(event) =>
                setForm({ ...form, name: event.target.value })
              }
            />
          </label>
          <label>
            Price
            <input
              required
              type="number"
              min="1"
              value={form.price}
              onChange={(event) =>
                setForm({ ...form, price: event.target.value })
              }
            />
          </label>
          <label>
            Category
            <input
              value={form.category}
              onChange={(event) =>
                setForm({ ...form, category: event.target.value })
              }
            />
          </label>
          <label>
            Description
            <input
              value={form.description}
              onChange={(event) =>
                setForm({ ...form, description: event.target.value })
              }
            />
          </label>
          <label className="inline-check">
            <input
              type="checkbox"
              checked={form.active}
              onChange={(event) =>
                setForm({ ...form, active: event.target.checked })
              }
            />{" "}
            Active
          </label>
          <div className="toolbar-actions">
            <button type="submit">Save product</button>
            <button
              type="button"
              className="secondary-button"
              onClick={() => {
                setForm(emptyProduct);
                setEditingSku("");
              }}
            >
              Clear
            </button>
          </div>
          {status && <div className="service-note">{status}</div>}
        </form>
        <section className="panel table-panel">
          <div className="panel-heading">
            <h2>Catalog</h2>
            <button onClick={loadProducts} disabled={loading}>
              {loading ? "Loading..." : "Refresh"}
            </button>
          </div>
          <table>
            <thead>
              <tr>
                <th>SKU</th>
                <th>Name</th>
                <th>Price</th>
                <th>Category</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {asArray(products).map((product) => (
                <tr key={product.sku}>
                  <td>{product.sku}</td>
                  <td>{product.name}</td>
                  <td>Rs {product.price}</td>
                  <td>{product.category}</td>
                  <td>{product.active ? "Active" : "Disabled"}</td>
                  <td>
                    <div className="row-actions">
                      <button onClick={() => editProduct(product)}>Edit</button>
                      {product.active ? (
                        <button
                          className="danger-button"
                          onClick={() => deactivate(product.sku)}
                        >
                          Disable
                        </button>
                      ) : (
                        <button
                          className="secondary-button"
                          onClick={() => activate(product.sku)}
                        >
                          Activate
                        </button>
                      )}
                      <button
                        className="danger-button"
                        onClick={() => deleteProduct(product.sku)}
                      >
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {!asArray(products).length && (
            <div className="empty-state">No products loaded yet.</div>
          )}
        </section>
      </section>
    </AdminLayout>
  );
}
