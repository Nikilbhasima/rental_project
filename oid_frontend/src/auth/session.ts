import type { Role } from "../api/types";
import type { TokenResponse } from "./apiCall";
import { decodeJwt } from "./jwt";

export interface Session {
  userId: string;
  displayName: string;
  role: Role;
}

const ROLE_MAP: Record<string, Role> = {
  SUPER_ADMIN: "super_admin",
  OWNER: "owner",
  TENANT: "tenant",
};

export function sessionFromTokens(t: TokenResponse): Session | null {
  const access = decodeJwt<{ sub: string; roles?: string[]; role?: string }>(t.access_token);
  const id = decodeJwt<{ preferred_username?: string; email?: string }>(t.id_token);

  const raw = access.roles ?? (access.role ? [access.role] : []);
  const role = raw.map((r) => ROLE_MAP[r.replace(/^ROLE_/, "")]).find(Boolean);
  if (!role) return null; // unknown role = no session (fail closed)

  return {
    userId: access.sub,
    displayName: id.preferred_username ?? id.email ?? "User",
    role,
  };
}