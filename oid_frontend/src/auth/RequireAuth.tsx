import { useEffect, useState, type ReactNode } from "react";
import { Navigate } from "react-router";
import { refresh } from "./apiCall";
import { tokenStore } from "./tokenStore";

export default function RequireAuth({ children }: { children: ReactNode }) {
  const [status, setStatus] = useState<"loading" | "ok" | "denied">(
    tokenStore.getAccessToken() ? "ok" : "loading"
  );

  useEffect(() => {
    if (status !== "loading") return;
    // After a page reload memory is empty, so try the refresh cookie
    refresh()
      .then(() => setStatus("ok"))
      .catch(() => setStatus("denied"));
  }, [status]);

  if (status === "loading") return <div>Loading...</div>;
  if (status === "denied") return <Navigate to="/" replace />;
  return <>{children}</>;
}