import { useEffect, useRef, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../auth/useAuth';

export function Callback() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const { completeLogin } = useAuth();
  const [error, setError] = useState<string | null>(null);
  const ran = useRef(false);

  useEffect(() => {
    if (ran.current) return; // StrictMode guard — must not exchange twice
    ran.current = true;

    const err = params.get('error');
    if (err) {
      setError(params.get('error_description') ?? err);
      return;
    }
    const code = params.get('code');
    const state = params.get('state');
    if (!code || !state) {
      setError('Missing code or state.');
      return;
    }

    (async () => {
      try {
        const returnTo = await completeLogin(code, state);
        navigate(returnTo, { replace: true });
      } catch (e) {
        setError(e instanceof Error ? e.message : String(e));
      }
    })();
  }, [params, completeLogin, navigate]);

  if (error) {
    return (
      <div className="page">
        <h2>Sign-in failed</h2>
        <pre>{error}</pre>
        <button onClick={() => navigate('/', { replace: true })}>Back</button>
      </div>
    );
  }
  return <div className="page">Completing sign-in…</div>;
}