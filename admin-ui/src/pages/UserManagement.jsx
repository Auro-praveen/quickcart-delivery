import { useEffect, useState } from "react";
import AdminLayout from "../components/AdminLayout.jsx";
import { secureApi } from "../lib/secureApi.js";

const emptyForm = {
  email: "",
  name: "",
  tenantId: "quickcart",
  password: "",
  role: "SUPPORT",
  active: true,
};

function asArray(value) {
  if (Array.isArray(value)) return value;
  if (Array.isArray(value?.content)) return value.content;
  if (Array.isArray(value?.items)) return value.items;
  if (Array.isArray(value?.users)) return value.users;
  return [];
}

export default function UserManagement() {
  const [users, setUsers] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState("");
  const [status, setStatus] = useState("");
  const [editingId, setEditingId] = useState("");
  const [loading, setLoading] = useState(false);

  async function loadUsers() {
    setError("");
    setLoading(true);
    try {
      const data = await secureApi("/auth/users");
      setUsers(asArray(data));
    } catch (err) {
      setError(err.message);
      setUsers([]);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadUsers();
  }, []);

  function editUser(user) {
    setEditingId(user.id);
    setForm({
      email: user.email || "",
      name: user.name || "",
      tenantId: user.tenantId || "quickcart",
      password: "",
      role: user.roles?.[0] || "SUPPORT",
      active: user.active,
    });
    setStatus("");
    setError("");
  }

  function clearForm() {
    setEditingId("");
    setForm(emptyForm);
    setError("");
    setStatus("");
  }

  async function saveUser(event) {
    event.preventDefault();
    setError("");
    setStatus("");
    try {
      const body = {
        email: form.email,
        name: form.name,
        tenantId: form.tenantId,
        roles: [form.role],
        active: form.active,
      };
      if (form.password) {
        body.password = form.password;
      }
      if (!editingId && !body.password) {
        throw new Error("Password is required for new users.");
      }
      const wasEditing = Boolean(editingId);
      await secureApi(editingId ? `/auth/users/${editingId}` : "/auth/users", {
        method: editingId ? "PUT" : "POST",
        body: JSON.stringify(body),
      });
      clearForm();
      await loadUsers();
      setStatus(wasEditing ? "User updated." : "User created.");
    } catch (err) {
      setError(err.message);
    }
  }

  async function setUserActive(user) {
    setError("");
    try {
      await secureApi(
        `/auth/users/${user.id}/${user.active ? "deactivate" : "activate"}`,
        { method: "PATCH" },
      );
      await loadUsers();
      setStatus(`${user.email} ${user.active ? "disabled" : "activated"}.`);
    } catch (err) {
      setError(err.message);
    }
  }

  async function deleteUser(user) {
    setError("");
    setStatus("");
    try {
      await secureApi(`/auth/users/${user.id}`, { method: "DELETE" });
      if (editingId === user.id) {
        clearForm();
      }
      await loadUsers();
      setStatus(`${user.email} deleted.`);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <AdminLayout title="Users" eyebrow="Identity and role administration">
      <section className="content-grid">
        <form className="panel form-panel" onSubmit={saveUser}>
          <h2>{editingId ? "Update User" : "Create User"}</h2>
          <label>
            Email
            <input
              required
              value={form.email}
              onChange={(event) =>
                setForm({ ...form, email: event.target.value })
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
            Tenant
            <input
              value={form.tenantId}
              onChange={(event) =>
                setForm({ ...form, tenantId: event.target.value })
              }
            />
          </label>
          <label>
            Password
            <input
              required={!editingId}
              type="password"
              value={form.password}
              onChange={(event) =>
                setForm({ ...form, password: event.target.value })
              }
            />
          </label>
          <label>
            Role
            <select
              value={form.role}
              onChange={(event) =>
                setForm({ ...form, role: event.target.value })
              }
            >
              <option value="ADMIN">ADMIN</option>
              <option value="STORE_MANAGER">STORE_MANAGER</option>
              <option value="SUPPORT">SUPPORT</option>
              <option value="DELIVERY_AGENT">DELIVERY_AGENT</option>
            </select>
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
          {error && <div className="error">{error}</div>}
          {status && <div className="service-note">{status}</div>}
          <div className="toolbar-actions">
            <button>{editingId ? "Save user" : "Create user"}</button>
            <button
              type="button"
              className="secondary-button"
              onClick={clearForm}
            >
              Clear
            </button>
          </div>
        </form>
        <section className="panel table-panel">
          <div className="panel-heading">
            <h2>Users</h2>
            <button onClick={loadUsers} disabled={loading}>
              {loading ? "Loading..." : "Refresh"}
            </button>
          </div>
          {loading && (
            <div className="service-note">Loading users from auth-service.</div>
          )}
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Tenant</th>
                <th>Roles</th>
                <th>Last Login</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {asArray(users).map((user) => (
                <tr key={user.id}>
                  <td>{user.name}</td>
                  <td>{user.email}</td>
                  <td>{user.tenantId}</td>
                  <td>{user.roles?.join(", ")}</td>
                  <td>
                    {user.lastLoggedInAt
                      ? new Date(user.lastLoggedInAt).toLocaleString()
                      : "Never"}
                  </td>
                  <td>{user.active ? "Active" : "Disabled"}</td>
                  <td>
                    <div className="row-actions">
                      <button onClick={() => editUser(user)}>Edit</button>
                      <button
                        className={
                          user.active ? "danger-button" : "secondary-button"
                        }
                        onClick={() => setUserActive(user)}
                      >
                        {user.active ? "Disable" : "Activate"}
                      </button>
                      <button
                        className="danger-button"
                        onClick={() => deleteUser(user)}
                      >
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {!loading && !asArray(users).length && (
            <div className="empty-state">No users loaded yet.</div>
          )}
        </section>
      </section>
    </AdminLayout>
  );
}
