export const OIDC = {
  issuer: import.meta.env.VITE_OIDC_ISSUER ?? 'http://localhost:8080',
  clientId: 'react-client',
  scope: 'openid profile email',
  redirectUri: `${window.location.origin}/callback`,
} as const;


export const ENDPOINTS = {
  authorize: `${OIDC.issuer}/oauth2/authorize`,
  // Change these to relative paths so Vite proxies them!
  token: `/oauth2/token`,
  userinfo: `/userinfo`,
  logout: `/oauth2/token/logout`,
} as const;