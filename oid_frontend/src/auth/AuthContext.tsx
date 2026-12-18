import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState,
  useSyncExternalStore,
  type ReactNode,
} from "react";
import { useNavigate } from "react-router";
import { logout as oidcLogout, refresh } from "./apiCall";
import { sessionFromTokens, type Session } from "./session";
import { tokenStore } from "./tokenStore";

interface AuthValue {
  session: Session | null;
  booting: boolean;
  logout: () => Promise<void>;
}

const Ctx = createContext<AuthValue | null>(null);

export function homePath(s: Session) {
  return s.role === "owner" ? "/houses" : s.role === "tenant" ? "/tenant" : "/unsupported";
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const navigate = useNavigate();
  const tokens = useSyncExternalStore(tokenStore.subscribe, tokenStore.get);
  const session = useMemo(() => (tokens ? sessionFromTokens(tokens) : null), [tokens]);

  // After a hard reload memory is empty: try the refresh cookie once.
  // Skip on /callback (it does its own code exchange).
  const [booting, setBooting] = useState(
    () => !tokenStore.get() && window.location.pathname !== "/callback",
  );

  useEffect(() => {
    if (!booting) return;
    refresh()
      .catch(() => {})
      .finally(() => setBooting(false));
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  // Proactively refresh shortly before the access token expires (currently
  // 300s), so returning to an idle tab doesn't surface a 401 on the next
  // action. The 401 interceptors remain as a safety net. Timer resets on
  // every new token (tokens changes) and is cleared on logout/unmount.
  useEffect(() => {
    if (!tokens?.expires_in) return;
    const ms = Math.max((tokens.expires_in - 30) * 1000, 5_000);
    const timer = setTimeout(() => {
      refresh().catch(() => {});
    }, ms);
    return () => clearTimeout(timer);
  }, [tokens]);

const logout = async () => {
  await oidcLogout();
  navigate("/signed-out", { replace: true });
};

  return <Ctx.Provider value={{ session, booting, logout }}>{children}</Ctx.Provider>;
}

export function useAuth() {
  const v = useContext(Ctx);
  if (!v) throw new Error("useAuth must be used inside <AuthProvider>");
  return v;
}