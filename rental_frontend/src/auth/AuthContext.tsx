import { createContext, useCallback, useEffect, useMemo, useRef, useState, type ReactNode } from 'react';
import {
  beginLogin,
  clearCached,
  consumeReturnTo,
  exchangeCode,
  fetchUserInfo,
  getValidAccessToken,
  onBroadcast,
  refreshOnce,
  serverLogout,
  setCached,
  type TokenResponse,
  type UserInfo,
} from './oauth';

export type AuthStatus = 'initializing' | 'authenticated' | 'unauthenticated';

export interface AuthContextValue {
  status: AuthStatus;
  user: UserInfo | null;
  login: (returnTo?: string) => Promise<void>;
  completeLogin: (code: string, state: string) => Promise<string>; // returns returnTo
  logout: () => Promise<void>;
}

export const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [status, setStatus] = useState<AuthStatus>('initializing');
  const [user, setUser] = useState<UserInfo | null>(null);
  const [expiresAt, setExpiresAt] = useState<number | null>(null);
  const initDone = useRef(false);

  const hydrate = useCallback(async (tokens: TokenResponse) => {
    setCached(tokens);
    setExpiresAt(Date.now() + tokens.expires_in * 1000);
    try {
      const u = await fetchUserInfo(tokens.access_token);
      setUser(u);
      setStatus('authenticated');
    } catch {
      // userinfo failure with a fresh token is unusual; treat as signed-out
      setUser(null);
      setStatus('unauthenticated');
      clearCached();
    }
  }, []);

  // -------- silent login on mount (are we already signed in?) --------
  useEffect(() => {
    if (initDone.current) return; // StrictMode double-mount guard
    initDone.current = true;

    (async () => {
      try {
        const tokens = await refreshOnce(); // uses the HttpOnly cookie
        await hydrate(tokens);
      } catch {
        setStatus('unauthenticated');
      }
    })();
  }, [hydrate]);

  // -------- cross-tab sync --------
  useEffect(() => {
    return onBroadcast(async (msg) => {
      if (msg.type === 'logout') {
        clearCached();
        setUser(null);
        setStatus('unauthenticated');
      } else if (msg.type === 'token') {
        // another tab refreshed — adopt its token
        await hydrate(msg.tokens);
      }
    });
  }, [hydrate]);

  // -------- proactive refresh 60s before expiry --------
  useEffect(() => {
    if (status !== 'authenticated' || !expiresAt) return;
    const delay = Math.max(0, expiresAt - Date.now() - 60_000);
    const timer = window.setTimeout(() => {
      refreshOnce().catch(() => {
        clearCached();
        setUser(null);
        setStatus('unauthenticated');
      });
    }, delay);
    return () => window.clearTimeout(timer);
  }, [status, expiresAt]);

  // -------- public actions --------
  const login = useCallback((returnTo?: string) => beginLogin(returnTo), []);

  const completeLogin = useCallback(
    async (code: string, state: string) => {
      const tokens = await exchangeCode(code, state);
      await hydrate(tokens);
      return consumeReturnTo();
    },
    [hydrate],
  );

  const logout = useCallback(async () => {
    await serverLogout(); // broadcasts 'logout' to other tabs
    setUser(null);
    setStatus('unauthenticated');
    setExpiresAt(null);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({ status, user, login, completeLogin, logout }),
    [status, user, login, completeLogin, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}