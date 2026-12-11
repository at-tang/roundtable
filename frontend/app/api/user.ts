import { apiRequest } from "./apiCall";
import type {
  PresignUploadRequest,
  PresignUploadResponse,
} from "./types";

const USER_API_BASE = `${process.env.NEXT_PUBLIC_BACKEND ?? ""}/api/private/user`;

function appendSearchParams(
  baseUrl: string,
  params: Record<string, string | number | null | undefined>,
): string {
  const searchParams = new URLSearchParams();

  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== null) {
      searchParams.set(key, String(value));
    }
  }

  const query = searchParams.toString();
  return query ? `${baseUrl}?${query}` : baseUrl;
}

export function changeProfilePicture(
  body: PresignUploadRequest,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<PresignUploadResponse, PresignUploadRequest>(
    `${USER_API_BASE}/update/profile-picture`,
    { method: "PUT", body, token, signal },
  );
}

export function changeUsername(
  newUsername: string,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${USER_API_BASE}/update/username`, { newUsername });
  return apiRequest<void>(url, { method: "PUT", token, signal });
}