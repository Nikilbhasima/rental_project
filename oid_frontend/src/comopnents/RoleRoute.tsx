import { Outlet, Navigate, useLocation } from "react-router";
import type { Role } from "../api/types";
import AutoLogin from "./AutoLogin";
import { homePath, useAuth } from "../auth/AuthContext";

export default function RoleRoute({ role }: { role: Role }) {
  const { session, booting } = useAuth();
  const { pathname, search } = useLocation();
  if (booting) return <div>Loading...</div>;
  if (!session) return <AutoLogin returnTo={pathname + search} />;
  if (session.role !== role) return <Navigate to={homePath(session)} replace />;
  return <Outlet />;
}