
package com.nearus.nearus_api.dto;

public record DiscoverNearbyUserResponse(
        Long id,
        String nickname,
        String bio,
        String distanceBand,
        Double approximateLatitude,
        Double approximateLongitude
) {}
