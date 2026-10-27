
import { apiRequest } from "./api";

export interface UserProfile {
  id: number;
  nickname: string;
  email: string;
  bio: string | null;
  discoverable: boolean;
}

export interface UpdateProfileRequest {
  nickname: string;
  bio: string;
}

export function getMyProfile(): Promise<UserProfile> {
  return apiRequest<UserProfile>("/api/v1/users/me");
}

export function updateMyProfile(
  data: UpdateProfileRequest,
): Promise<UserProfile> {
  return apiRequest<UserProfile>("/api/v1/users/me", {
    method: "PATCH",
    body: JSON.stringify(data),
  });
}
