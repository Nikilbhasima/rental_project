import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/useAuth';

export function Logout() {
  const { logout } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    void logout().finally(() => navigate('/', { replace: true }));
  }, [logout, navigate]);

  return <div className="page">Signing out…</div>;
}