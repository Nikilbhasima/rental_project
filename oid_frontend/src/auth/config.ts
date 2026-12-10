export const OIDC = {
  issuer: import.meta.env.VITE_OIDC_ISSUER ?? "http://localhost:8081",
  clientId: "react-client",
  scope: "openid profile email",
  redirectUri: `${window.location.origin}/callback`,
} as const;

export const ENDPOINTS = {
  // Full-page navigation to the auth server (not proxied)
  authorize: `${OIDC.issuer}/oauth2/authorize`,
  // Relative paths so the Vite proxy forwards them (same origin, no CORS)
  token: "/oauth2/token",
  userinfo: "/userinfo",
  logout: "/oauth2/token/logout",
} as const;