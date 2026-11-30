import { apiRequest } from "./apiCall";
import type { UserProfileDto } from "./types";

const AUTH_API_BASE = `${process.env.BACKEND ?? ""}/api/private/auth`;

export function syncUser(
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<UserProfileDto>(
    `${AUTH_API_BASE}/sync-user`,
    { method: "POST", token, signal },
  );
}