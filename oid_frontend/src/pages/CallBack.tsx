import { useEffect, useRef } from "react";
import { useNavigate, useSearchParams } from "react-router";
import { exchangeCode } from "../auth/apiCall";

function CallBack() {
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
      .then((tokens) => {
        console.log("tokens:", tokens);
        const returnTo = sessionStorage.getItem("oidc.returnTo") ?? "/app";
        sessionStorage.removeItem("oidc.returnTo");
        navigate(returnTo, { replace: true }); // removes ?code=... from the URL
      })
      .catch((e) => {
        console.error(e);
        navigate("/", { replace: true });
      });
  }, []);

  return <div>Signing you in...</div>;
}

export default CallBack;