
import { apiRequest } from "./api";

// Profile data returned by nearby discovery.
// These are approximate map positions, never raw GPS coordinates.
export interface DiscoverUser {
  id: number;
  nickname: string;
  bio: string | null;
  distanceBand:
    | "WITHIN_300M"
    | "300_TO_600M"
    | "600M_TO_1KM"
    | "OVER_1KM"
    | "DISTANCE_UNAVAILABLE";
  approximateLatitude: number | null;
  approximateLongitude: number | null;
}

export interface DiscoverResponse {
  users: DiscoverUser[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export async function discoverUsers(
  page = 0,
  size = 20,
): Promise<DiscoverResponse> {
  return apiRequest<DiscoverResponse>(
    `/api/v1/users/discover/nearby?page=${page}&size=${size}`,
  );
}
