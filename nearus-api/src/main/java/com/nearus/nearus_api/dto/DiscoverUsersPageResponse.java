package com.nearus.nearus_api.dto;

import java.util.List;

public record DiscoverUsersPageResponse(
    List<DiscoverUserResponse> users,
    int page,
    int size,
    long totalElements,
    int totalPages
) {}