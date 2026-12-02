import { useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../auth/useAuth';

export function Landing() {
  const { status, login } = useAuth();
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const next = params.get('next') ?? '/app';

  // If already signed in, skip the button
  useEffect(() => {
    if (status === 'authenticated') navigate(next, { replace: true });
  }, [status, navigate, next]);

  if (status === 'initializing') return <div className="page">Checking session…</div>;
  if (status === 'authenticated') return null;

  return (
    <div className="page">
      <h1>Rental</h1>
      <p>Sign in to continue.</p>
      <button onClick={() => void login(next)}>Sign in</button>
    </div>
  );
}