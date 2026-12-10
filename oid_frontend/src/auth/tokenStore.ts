import type { TokenResponse } from "./apiCall";

// Kept in memory only: never localStorage/sessionStorage
let tokens: TokenResponse | null = null;
const listeners = new Set<() => void>();
const emit = () => listeners.forEach((l) => l());

export const tokenStore = {
  get: () => tokens,
  getAccessToken: () => tokens?.access_token ?? null,
  set: (t: TokenResponse) => {
    tokens = t;
    emit();
  },
  clear: () => {
    tokens = null;
    emit();
  },
  subscribe: (l: () => void) => {
    listeners.add(l);
    return () => {
      listeners.delete(l);
    };
  },
};