export type HttpMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";

export interface ApiRequestOptions<TBody = unknown> {
  method?: HttpMethod;
  body?: TBody;
  token?: string | null;
  headers?: HeadersInit;
  signal?: AbortSignal;
}

export interface SearchQueryParamsDto {
  limit: number;
  offset: number;
  query: string | null;
  time: string | null;
  id: number | null;
}

export interface SearchQueryResultDto<T> {
  nextPage: boolean;
  totalEntries: number;
  elements: T[];
}

export interface UserDto {
  email: string;
  name: string;
}

export interface UserProfileDto {
  id: number;
  email: string;
  username: string;
  profilePicture: string;
}

// A channel only ever belongs to a group OR a folder exclusively
export interface CreateChannelDto {
  id: number | null;
  name: string;
  description: string;
  type: string;
  groupId: number | null;
  folderId: number | null;
  totalMessages: number;
  groupProfilePicture: string;
  groupName: string;
}

export interface ChannelThumbnailDto {
  id: number;
  name: string;
  description: string;
}

export type ChannelDetailDto = {
  id: number;
  name: string;
  description: string;
  type: string;
  groupId: number | null;
  folderId: number | null;
  totalMessages: number;
  groupProfilePicture: string;
  groupName: string;
};

export interface MessageDto {
  id: number,
  username: string;
  userId: number;
  profilePicture: string;
  content: string;
  dateCreated: string;
  channelId: number;
  pinned: boolean;
}

export interface CreateMessageDto {
  content: string;
  channelId: number;
  pinned: boolean;
}

export interface CreateGroupDto {
  name: string;
  description: string;
}

export interface EditGroupDescriptionDto {
  description: string;
}

export interface GroupThumbnailDto {
  id: number;
  name: string;
  description: string;
  profilePicture: string;
  banner: string;
  memberCount: number;
  userJoined: boolean;
}

export interface GroupDetailDto {
  id: number;
  name: string;
  description: string;
  profilePicture: string;
  banner: string;
  memberCount: number;
  channels: ChannelThumbnailDto[];
  folders: FolderDetailDto[];
  dateCreated: string;
  dateLastUpdated: string;
}

export interface CreateFolderDto {
  name: string;
  description: string;
  groupId: number;
}

export interface EditFolderMetadataDto {
  folderId: number;
  name: string;
  description: string;
}

export interface FolderThumbnailDto {
  id: number;
  name: string;
  description: string;
  totalScore: number;
}

export interface FolderDetailDto {
  id: number;
  name: string;
  description: string;
  totalScore: number;
  totalUsersScored: number;
  views: number;
  dateCreated: string;
  dateLastUpdated: string;
  channels: ChannelThumbnailDto[];
  resources: ResourceDetailDto[];
  groupId: number | null;
}

export interface CreateNewResourceDto {
  id: number | null;
  name: string;
  type: string;
  folderId: number;
  contentType: string;
  fileSize: number;
  rtfContent: string;
}

export interface ResourceDetailDto {
  name: string;
  type: string;
  link: string;
  id: number;
  folderId: number;
  groupId: number;
  position: number;
}

export interface ResourceThumbnailDto {
  id: number;
  title: string;
  type: string;
}

export interface PresignUploadRequest {
  contentType: string;
  fileSize: number;
}

export interface PresignUploadResponse {
  key: string;
  link: string;
}

export interface UploadUrlDto {
  uploadUrl: string;
  fileName: string;
}