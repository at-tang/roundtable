import { apiRequest } from "./apiCall";
import type {
  CreateFolderDto,
  EditFolderMetadataDto,
  FolderDetailDto,
  CreateNewResourceDto,
  ResourceDetailDto,
  SearchQueryParamsDto,
  SearchQueryResultDto,
  PresignUploadResponse,
} from "./types";

const FOLDER_API_BASE = `${process.env.NEXT_PUBLIC_BACKEND ?? ""}/api/private/folder`;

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

export function createFolder(
  body: CreateFolderDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<number, CreateFolderDto>(
    `${FOLDER_API_BASE}/create`,
    { method: "POST", body, token, signal },
  );
}

export function editFolderMetadata(
  body: EditFolderMetadataDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<void, EditFolderMetadataDto>(
    `${FOLDER_API_BASE}/edit/metadata`,
    { method: "PUT", body, token, signal },
  );
}

export function getGroupFoldersPaginated(
  query: SearchQueryParamsDto,
  groupId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${FOLDER_API_BASE}/get/group`, {
    limit: query.limit,
    offset: query.offset,
    query: query.query,
    time: query.time,
    id: query.id,
    groupId,
  });

  return apiRequest<SearchQueryResultDto<FolderDetailDto>>(
    url,
    { method: "GET", token, signal },
  );
}

export function getFolderDetail(
  folderId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${FOLDER_API_BASE}/get/detail`, { folderId });
  return apiRequest<FolderDetailDto>(
    url,
    { method: "GET", token, signal },
  );
}

export function deleteFolderFromGroup(
  folderId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${FOLDER_API_BASE}/delete/group`, { folderId });
  return apiRequest<void>(
    url,
    { method: "DELETE", token, signal },
  );
}

export function createExternalResource(
  body: CreateNewResourceDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<PresignUploadResponse, CreateNewResourceDto>(
    `${FOLDER_API_BASE}/resource/create/external`,
    { method: "POST", body, token, signal },
  );
}

export function createResourceChunksUsingKey(
  key: string,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${FOLDER_API_BASE}/resource/chunks`, { key });
  return apiRequest<void>(
    url,
    { method: "POST", token, signal },
  );
}

export function createRichTextResource(
  body: CreateNewResourceDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<number, CreateNewResourceDto>(
    `${FOLDER_API_BASE}/resource/create/richtext`,
    { method: "POST", body, token, signal },
  );
}

export function editRichTextResource(
  body: CreateNewResourceDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<unknown, CreateNewResourceDto>(
    `${FOLDER_API_BASE}/resource/edit/richtext`,
    { method: "PUT", body, token, signal },
  );
}

export function removeResourceFromFolder(
  resourceId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${FOLDER_API_BASE}/resource/delete/folder`, { resourceId });
  return apiRequest<void>(
    url,
    { method: "DELETE", token, signal },
  );
}

export function getResourceDetail(
  resourceId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${FOLDER_API_BASE}/resource/get/detail`, { resourceId });
  return apiRequest<ResourceDetailDto>(
    url,
    { method: "GET", token, signal },
  );
}

export function createFolderRating(
  folderId: number,
  rating: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${FOLDER_API_BASE}/rating/create`, { folderId, rating });
  return apiRequest<void>(
    url,
    { method: "POST", token, signal },
  );
}

export function editFolderRating(
  folderId: number,
  rating: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${FOLDER_API_BASE}/rating/edit`, { folderId, rating });
  return apiRequest<void>(
    url,
    { method: "PUT", token, signal },
  );
}

export function removeFolderRating(
  folderId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${FOLDER_API_BASE}/rating/delete`, { folderId });
  return apiRequest<void>(
    url,
    { method: "DELETE", token, signal },
  );
}