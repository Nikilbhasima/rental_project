import { useEffect, useRef } from "react";
import { beginLogin } from "../auth/apiCall";

export default function AutoLogin({ returnTo = "/" }: { returnTo?: string }) {
  const ran = useRef(false); // StrictMode runs effects twice in dev; a second call would overwrite the PKCE verifier
  useEffect(() => {
    if (ran.current) return;
    ran.current = true;
    void beginLogin(returnTo);
  }, [returnTo]);

  return <div>Redirecting to sign in...</div>;
}