import { apiRequest } from "./apiCall";
import type {
  CreateGroupDto,
  EditGroupDescriptionDto,
  GroupDetailDto,
  GroupThumbnailDto,
  SearchQueryParamsDto,
  SearchQueryResultDto,
} from "./types";

const GROUP_API_BASE = `${process.env.NEXT_PUBLIC_BACKEND ?? ""}/api/private/group`;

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

export function addUserToGroup(
  groupId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${GROUP_API_BASE}/add`, { groupId });
  return apiRequest<void>(url, { method: "POST", token, signal });
}

export function removeUserFromGroupSelf(
  groupId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${GROUP_API_BASE}/remove`, { groupId });
  return apiRequest<void>(url, { method: "DELETE", token, signal });
}

export function createGroup(
  body: CreateGroupDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<number, CreateGroupDto>(
    `${GROUP_API_BASE}/create`,
    { method: "POST", body, token, signal },
  );
}

export function updateGroupProfilePicture(
  groupId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${GROUP_API_BASE}/update/profile-picture`, { groupId });
  return apiRequest<string>(url, { method: "PUT", token, signal });
}

export function updateGroupDescription(
  body: EditGroupDescriptionDto,
  groupId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${GROUP_API_BASE}/update/description`, { groupId });
  return apiRequest<void, EditGroupDescriptionDto>(
    url,
    { method: "PUT", body, token, signal },
  );
}

export function getUserGroups(
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<GroupThumbnailDto[]>(
    `${GROUP_API_BASE}/get/user`,
    { method: "GET", token, signal },
  );
}

export function getGroupsPaginated(
  query: SearchQueryParamsDto,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${GROUP_API_BASE}/get/paginated`, {
    limit: query.limit,
    offset: query.offset,
    query: query.query,
    time: query.time,
  });

  return apiRequest<SearchQueryResultDto<GroupThumbnailDto>>(
    url,
    { method: "GET", token, signal },
  );
}

export function getGroupDetails(
  groupId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${GROUP_API_BASE}/get/detail`, { groupId });
  return apiRequest<GroupDetailDto>(url, { method: "GET", token, signal });
}