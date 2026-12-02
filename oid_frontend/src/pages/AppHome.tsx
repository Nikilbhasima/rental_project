import { useEffect, useState } from "react";
import { Link } from "react-router";
import { getUserInfo, refresh } from "../auth/apiCall";
import { tokenStore } from "../auth/tokenStore";

interface UserInfo {
  sub: string;
  preferred_username?: string;
  email?: string;
  email_verified?: boolean;
}

function AppHome() {
  const [user, setUser] = useState<UserInfo | null>(null);
  const [token, setToken] = useState(tokenStore.getAccessToken());
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    getUserInfo().then(setUser).catch(console.error);
  }, []);

  // Manual refresh: uses the refresh_token cookie, rotates it, gets a new access token
  async function handleRefresh() {
    setBusy(true);
    setMessage("");
    try {
      const t = await refresh();
      setToken(t.access_token);
      setMessage(`Refreshed at ${new Date().toLocaleTimeString()} (expires in ${t.expires_in}s)`);
    } catch (e) {
      setMessage(`Refresh failed: ${(e as Error).message}`);
    } finally {
      setBusy(false);
    }
  }

  // Hard reload: memory is lost, RequireAuth restores the session via the cookie
  function handleHardReload() {
    window.location.reload();
  }

  return (
    <div className="page">
      <div className="card wide">
        <div className="header">
          <h2>App Home</h2>
          <Link to="/logout" className="btn danger">Logout</Link>
        </div>

        <h3>Profile</h3>
        {user ? (
          <dl className="user-grid">
            <dt>Username</dt><dd>{user.preferred_username}</dd>
            <dt>Email</dt>
            <dd>
              {user.email}{" "}
              {user.email_verified && <span className="badge">verified</span>}
            </dd>
            <dt>User ID</dt><dd>{user.sub}</dd>
          </dl>
        ) : (
          <p className="subtitle">Loading profile...</p>
        )}

        <h3>Session tools</h3>
        <div className="actions">
          <button className="btn" onClick={handleRefresh} disabled={busy}>
            {busy ? "Refreshing..." : "Refresh token now"}
          </button>
          <button className="btn secondary" onClick={handleHardReload}>
            Hard reload
          </button>
        </div>
        {message && <p className="subtitle">{message}</p>}

        <h3>Access token (debug)</h3>
        <pre>{token}</pre>
      </div>
    </div>
  );
}

export default AppHome;