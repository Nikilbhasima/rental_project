import { useState } from 'react';
import { useAuth } from '../auth/useAuth';
import { apiFetch } from '../auth/apiClient';
import { ENDPOINTS } from '../auth/config';
import { getValidAccessToken, refreshOnce } from '../auth/oauth';

export function AppHome() {
  const { user, logout } = useAuth();
  const [output, setOutput] = useState('');
  const [busy, setBusy] = useState(false);

  const callUserinfo = async () => {
    setBusy(true);
    setOutput('');
    try {
      const res = await apiFetch(ENDPOINTS.userinfo);
      setOutput(`${res.status}\n${await res.text()}`);
    } catch (e) {
      setOutput(`error: ${e instanceof Error ? e.message : e}`);
    } finally {
      setBusy(false);
    }
  };

  const manualRefresh = async () => {
    setBusy(true);
    try {
      await refreshOnce();
      const t = await getValidAccessToken();
      setOutput(`refreshed. token starts: ${t.slice(0, 24)}…`);
    } catch (e) {
      setOutput(`refresh failed: ${e instanceof Error ? e.message : e}`);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="page">
      <h1>Hi, {user?.preferred_username ?? user?.sub}</h1>
      {user?.email && <p>{user.email} {user.email_verified ? '✓' : ''}</p>}

      <div style={{ display: 'flex', gap: 8, marginTop: 16, flexWrap: 'wrap' }}>
        <button onClick={callUserinfo} disabled={busy}>Call /userinfo</button>
        <button onClick={manualRefresh} disabled={busy}>Force refresh</button>
        <button onClick={() => void logout()}>Sign out</button>
      </div>

      {output && <pre style={{ marginTop: 16 }}>{output}</pre>}
    </div>
  );
}