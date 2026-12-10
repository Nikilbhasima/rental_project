import { useEffect, useRef } from "react";
import { useNavigate, useSearchParams } from "react-router";
import { exchangeCode } from "../auth/apiCall";

export default function CallBack() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const ran = useRef(false); // StrictMode runs effects twice in dev

  useEffect(() => {
    if (ran.current) return;
    ran.current = true;

    const error = params.get("error");
    const code = params.get("code");
    const state = params.get("state");

    if (error || !code || !state) {
      console.error("Login failed:", error ?? "missing code/state");
      navigate("/", { replace: true });
      return;
    }

    exchangeCode(code, state)
      .then(() => {
        const returnTo = sessionStorage.getItem("oidc.returnTo") ?? "/";
        sessionStorage.removeItem("oidc.returnTo");
        navigate(returnTo, { replace: true }); // also removes ?code=... from the URL
      })
      .catch((e) => {
        console.error(e);
        navigate("/", { replace: true });
      });
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  return <div>Signing you in...</div>;
}