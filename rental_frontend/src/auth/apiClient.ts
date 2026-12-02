import { getValidAccessToken } from './oauth';

/**
 * Fetch wrapper: attaches the bearer token, retries once on 401.
 * The 401 path covers server-side invalidation (e.g. logout in another tab).
 */
export async function apiFetch(input: string, init: RequestInit = {}): Promise<Response> {
  const token = await getValidAccessToken();
  const headers = new Headers(init.headers);
  headers.set('Authorization', `Bearer ${token}`);

  let res = await fetch(input, { ...init, headers });
  if (res.status === 401) {
    // force a refresh attempt and retry
    const fresh = await getValidAccessToken(); // may return cached if still fresh
    headers.set('Authorization', `Bearer ${fresh}`);
    res = await fetch(input, { ...init, headers });
  }
  return res;
}