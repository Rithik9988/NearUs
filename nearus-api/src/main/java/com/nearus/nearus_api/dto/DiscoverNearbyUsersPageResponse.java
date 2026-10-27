
package com.nearus.nearus_api.dto;

import java.util.List;

public record DiscoverNearbyUsersPageResponse(
    List<DiscoverNearbyUserResponse> users,
    int page,
    int size,
    long totalElements,
    int totalPages
) {}
