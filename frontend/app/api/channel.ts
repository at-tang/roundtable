import { apiRequest } from "./apiCall";
import type {
  ChannelDetailDto,
  CreateChannelDto,
  CreateMessageDto,
  MessageDto,
  SearchQueryParamsDto,
  SearchQueryResultDto,
} from "./types";

const CHANNEL_API_BASE = `${process.env.NEXT_PUBLIC_BACKEND ?? ""}/api/private/channel`;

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

export function createChannel(
  body: CreateChannelDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<number, CreateChannelDto>(
    `${CHANNEL_API_BASE}/create`,
    { method: "POST", body, token, signal },
  );
}

export function getChannelDetails(
  channelId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${CHANNEL_API_BASE}/get/detail`, { channelId });

  return apiRequest<ChannelDetailDto>(
    url,
    { method: "GET", token, signal },
  );
}

export function editChannelMetadata(
  body: CreateChannelDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<void, CreateChannelDto>(
    `${CHANNEL_API_BASE}/edit/metadata`,
    { method: "PUT", body, token, signal },
  );
}

export function deleteChannel(
  channelId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${CHANNEL_API_BASE}/delete`, { channelId });
  return apiRequest<void>(
    url,
    { method: "DELETE", token, signal },
  );
}

export function createMessage(
  body: CreateMessageDto,
  token: string | null,
  signal?: AbortSignal,
) {
  return apiRequest<MessageDto, CreateMessageDto>(
    `${CHANNEL_API_BASE}/message/create`,
    { method: "POST", body, token, signal },
  );
}

export function getMessagesPaginated(
  query: SearchQueryParamsDto,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(`${CHANNEL_API_BASE}/message/get`, {
    limit: query.limit,
    offset: query.offset,
    query: query.query,
    time: query.time,
    id: query.id,
  });

  return apiRequest<SearchQueryResultDto<MessageDto>>(
    url,
    { method: "POST", token, signal },
  );
}

export function getLatestPinnedMessageByChannel(
  channelId: number,
  token: string | null,
  signal?: AbortSignal,
) {
  const url = appendSearchParams(
    `${CHANNEL_API_BASE}/message/get/pinned/one`,
    { channelId },
  );

  return apiRequest<MessageDto[]>(
    url,
    { method: "GET", token, signal },
  );
}