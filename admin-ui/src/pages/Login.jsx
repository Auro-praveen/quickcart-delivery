import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { ShieldCheck } from "lucide-react";
import { hasActiveSession, login } from "../lib/auth.js";

export default function Login() {
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (hasActiveSession()) {
      navigate("/dashboard", { replace: true });
    }
  }, [navigate]);

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setLoading(true);
    try {
      const user = await login(email, password);
      if (!user.roles.some((role) => ["ADMIN", "STORE_MANAGER", "SUPPORT"].includes(role))) {
        throw new Error("This account cannot access the admin UI.");
      }
      navigate("/dashboard", { replace: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="login-screen admin-login">
      <form className="login-panel" onSubmit={handleSubmit}>
        <ShieldCheck size={34} />
        <h1>QuickCart Admin</h1>
        <p>Sign in with an active admin, store manager, or support account.</p>
        <label>Email<input required value={email} onChange={(event) => setEmail(event.target.value)} /></label>
        <label>Password<input required type="password" value={password} onChange={(event) => setPassword(event.target.value)} /></label>
        {error && <div className="error">{error}</div>}
        <button disabled={loading}>{loading ? "Signing in..." : "Sign in"}</button>
      </form>
    </main>
  );
}
