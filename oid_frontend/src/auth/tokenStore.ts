import type { TokenResponse } from "./apiCall";

// Kept in memory only: never localStorage/sessionStorage
let tokens: TokenResponse | null = null;

export const tokenStore = {
  get: () => tokens,
  getAccessToken: () => tokens?.access_token ?? null,
  set: (t: TokenResponse) => {
    tokens = t;
  },
  clear: () => {
    tokens = null;
  },
};