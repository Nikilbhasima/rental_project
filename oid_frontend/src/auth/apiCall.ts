import { ENDPOINTS, OIDC } from "./config";
import { randomUrlSafe, sha256 } from "./pkce";
import { tokenStore } from "./tokenStore";

export interface TokenResponse {
  access_token: string;
  id_token: string;
  token_type: string;
  expires_in: number;
  scope: string;
  // no refresh_token: it comes back as an HttpOnly cookie
}

const PKCE_KEY = "oidc.pkce";
const RETURN_KEY = "oidc.returnTo";

// ---------- 1. start login ----------
export async function beginLogin(returnTo = "/app"): Promise<void> {
  const verifier = randomUrlSafe(64);
  const state = randomUrlSafe(16);
  const challenge = await sha256(verifier);

  sessionStorage.setItem(PKCE_KEY, JSON.stringify({ verifier, state }));
  sessionStorage.setItem(RETURN_KEY, returnTo);

  const url = new URL(ENDPOINTS.authorize);
  url.searchParams.set("response_type", "code");
  url.searchParams.set("client_id", OIDC.clientId);
  url.searchParams.set("redirect_uri", OIDC.redirectUri);
  url.searchParams.set("scope", OIDC.scope);
  url.searchParams.set("state", state);
  url.searchParams.set("code_challenge", challenge);
  url.searchParams.set("code_challenge_method", "S256");

  window.location.assign(url.toString());
}

// ---------- 2. exchange code for tokens ----------
export async function exchangeCode(
  code: string,
  state: string
): Promise<TokenResponse> {
  const raw = sessionStorage.getItem(PKCE_KEY);
  sessionStorage.removeItem(PKCE_KEY);
  if (!raw) throw new Error("No PKCE state: did you start login in this tab?");

  const stored = JSON.parse(raw) as { verifier: string; state: string };
  if (stored.state !== state) throw new Error("State mismatch (possible CSRF)");

  const res = await fetch(ENDPOINTS.token, {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    credentials: "include", // lets the browser store the refresh cookie
    body: new URLSearchParams({
      grant_type: "authorization_code",
      code,
      redirect_uri: OIDC.redirectUri,
      client_id: OIDC.clientId,
      code_verifier: stored.verifier,
    }),
  });
  if (!res.ok) {
    throw new Error(`token exchange failed: ${res.status} ${await res.text()}`);
  }

  const tokens = (await res.json()) as TokenResponse;
  tokenStore.set(tokens);
  return tokens;
}

// ---------- 3. refresh (single-flight) ----------
let refreshPromise: Promise<TokenResponse> | null = null;

export function refresh(): Promise<TokenResponse> {
  if (refreshPromise) return refreshPromise; // reuse the in-flight call

  refreshPromise = (async () => {
    const res = await fetch(ENDPOINTS.token, {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      credentials: "include", // browser sends the refresh_token cookie
      body: new URLSearchParams({
        grant_type: "refresh_token",
        client_id: OIDC.clientId,
      }),
    });
    if (!res.ok) {
      tokenStore.clear();
      throw new Error(`refresh failed: ${res.status}`);
    }
    const t = (await res.json()) as TokenResponse;
    tokenStore.set(t);
    return t;
  })().finally(() => {
    refreshPromise = null;
  });

  return refreshPromise;
}

// ---------- 4. authenticated fetch with one retry ----------
export async function fetchWithAuth(url: string, init: RequestInit = {}) {
  const call = () =>
    fetch(url, {
      ...init,
      headers: {
        ...(init.headers ?? {}),
        Authorization: `Bearer ${tokenStore.getAccessToken()}`,
      },
    });

  let res = await call();
  if (res.status === 401) {
    await refresh(); // throws if the session is gone
    res = await call();
  }
  return res;
}

export async function getUserInfo() {
  const res = await fetchWithAuth(ENDPOINTS.userinfo);
  if (!res.ok) throw new Error(`userinfo failed: ${res.status}`);
  return res.json();
}

// ---------- 5. logout ----------
export async function logout(): Promise<void> {
  try {
    await fetch(ENDPOINTS.logout, { method: "POST", credentials: "include" });
  } finally {
    tokenStore.clear();
  }
}