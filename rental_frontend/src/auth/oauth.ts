import { ENDPOINTS, OIDC } from './config';
import { randomUrlSafe, sha256 } from './pkce';

// ---------- types ----------
export interface TokenResponse {
  access_token: string;
  token_type: string;
  expires_in: number;
  scope: string;
  // no refresh_token: it comes back as an HttpOnly cookie
}

export interface UserInfo {
  sub: string;
  preferred_username?: string;
  email?: string;
  email_verified?: boolean;
}

// ---------- token cache (module-level, shared by everyone) ----------
interface Cached { token: string; expiresAt: number }
let cached: Cached | null = null;
let inflight: Promise<TokenResponse> | null = null;

const SKEW_MS = 30_000; // treat token as expired 30s early

export function setCached(tokens: TokenResponse): void {
  cached = { token: tokens.access_token, expiresAt: Date.now() + tokens.expires_in * 1000 };
}

export function clearCached(): void {
  cached = null;
}

function cachedIsFresh(): boolean {
  return !!cached && cached.expiresAt - SKEW_MS > Date.now();
}

// ---------- cross-tab sync ----------
const channel = typeof BroadcastChannel !== 'undefined' ? new BroadcastChannel('oidc') : null;

export function onBroadcast(handler: (msg: { type: 'token'; tokens: TokenResponse } | { type: 'logout' }) => void): () => void {
  if (!channel) return () => {};
  const h = (e: MessageEvent) => handler(e.data);
  channel.addEventListener('message', h);
  return () => channel.removeEventListener('message', h);
}

function broadcast(msg: unknown): void {
  channel?.postMessage(msg);
}

// ---------- login flow ----------
const PKCE_KEY = 'oidc.pkce';
const RETURN_KEY = 'oidc.returnTo';

export async function beginLogin(returnTo = '/'): Promise<void> {
  const verifier = randomUrlSafe(64);
  const state = randomUrlSafe(16);
  const challenge = await sha256(verifier);

  sessionStorage.setItem(PKCE_KEY, JSON.stringify({ verifier, state }));
  sessionStorage.setItem(RETURN_KEY, returnTo);

  const url = new URL(ENDPOINTS.authorize);
  url.searchParams.set('response_type', 'code');
  url.searchParams.set('client_id', OIDC.clientId);
  url.searchParams.set('redirect_uri', OIDC.redirectUri);
  url.searchParams.set('scope', OIDC.scope);
  url.searchParams.set('state', state);
  url.searchParams.set('code_challenge', challenge);
  url.searchParams.set('code_challenge_method', 'S256');

  window.location.assign(url.toString());
}

export function consumeReturnTo(): string {
  const to = sessionStorage.getItem(RETURN_KEY) ?? '/';
  sessionStorage.removeItem(RETURN_KEY);
  return to;
}

export async function exchangeCode(code: string, state: string): Promise<TokenResponse> {
  const raw = sessionStorage.getItem(PKCE_KEY);
  sessionStorage.removeItem(PKCE_KEY);
  if (!raw) throw new Error('No PKCE state — did you start login in this tab?');
  const stored = JSON.parse(raw) as { verifier: string; state: string };
  if (stored.state !== state) throw new Error('State mismatch (possible CSRF)');

  const res = await fetch(ENDPOINTS.token, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    credentials: 'include', // ← receive the refresh cookie
    body: new URLSearchParams({
      grant_type: 'authorization_code',
      code,
      redirect_uri: OIDC.redirectUri,
      client_id: OIDC.clientId,
      code_verifier: stored.verifier,
    }),
  });
  if (!res.ok) throw new Error(`token exchange failed: ${res.status} ${await res.text()}`);

  const tokens = (await res.json()) as TokenResponse;
  setCached(tokens);
  broadcast({ type: 'token', tokens });
  return tokens;
}

// ---------- refresh ----------
async function doRefreshRequest(): Promise<TokenResponse> {
  const res = await fetch(ENDPOINTS.token, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    credentials: 'include', // ← send the refresh cookie
    body: new URLSearchParams({
      grant_type: 'refresh_token',
      client_id: OIDC.clientId, // required by your converter
    }),
  });
  if (!res.ok) throw new Error(`refresh failed: ${res.status}`);
  const tokens = (await res.json()) as TokenResponse;
  setCached(tokens);
  broadcast({ type: 'token', tokens });
  return tokens;
}

/**
 * Single-flight refresh. Concurrent callers share one in-flight request.
 * Cross-tab: only one tab holds `navigator.locks.lock('oidc.refresh')` at a time,
 * so two tabs cannot rotate the same cookie simultaneously (server revokes on reuse).
 */
export async function refreshOnce(): Promise<TokenResponse> {
  if (inflight) return inflight;

  const guarded = async (): Promise<TokenResponse> => {
    if (cachedIsFresh() && cached) {
      // Another tab may have refreshed while we waited for the lock.
      return {
        access_token: cached.token,
        token_type: 'Bearer',
        expires_in: Math.floor((cached.expiresAt - Date.now()) / 1000),
        scope: '',
      };
    }
    return doRefreshRequest();
  };

  const p: Promise<TokenResponse> = navigator.locks
    ? navigator.locks.request('oidc.refresh', guarded)
    : guarded();

  inflight = p;
  try {
    return await p;
  } finally {
    if (inflight === p) inflight = null;
  }
}

export async function getValidAccessToken(): Promise<string> {
  if (cachedIsFresh() && cached) return cached.token;
  return (await refreshOnce()).access_token;
}

// ---------- user info ----------
export async function fetchUserInfo(accessToken: string): Promise<UserInfo> {
  const res = await fetch(ENDPOINTS.userinfo, { headers: { Authorization: `Bearer ${accessToken}` } });
  if (!res.ok) throw new Error(`userinfo failed: ${res.status}`);
  return (await res.json()) as UserInfo;
}

// ---------- logout ----------
export async function serverLogout(): Promise<void> {
  try {
    await fetch(ENDPOINTS.logout, { method: 'POST', credentials: 'include' });
  } finally {
    clearCached();
    broadcast({ type: 'logout' });
  }
}