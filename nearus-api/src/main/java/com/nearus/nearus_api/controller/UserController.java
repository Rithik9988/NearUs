package com.nearus.nearus_api.controller;
import com.nearus.nearus_api.dto.DiscoverNearbyUsersPageResponse;
import com.nearus.nearus_api.dto.MeResponse;
import com.nearus.nearus_api.service.UserDiscoveryService;
import com.nearus.nearus_api.service.UserProfileService;
import com.nearus.nearus_api.dto.UpdateLocationRequest;
import com.nearus.nearus_api.dto.LocationSharingResponse;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.nearus.nearus_api.dto.UpdateProfileRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.nearus.nearus_api.dto.DiscoverUsersPageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserDiscoveryService userDiscoveryService;
    private final UserProfileService userProfileService;

   public UserController(
        UserProfileService userProfileService,
        UserDiscoveryService userDiscoveryService) {
    this.userProfileService = userProfileService;
    this.userDiscoveryService = userDiscoveryService;
}
   
    @GetMapping("/me")
    public MeResponse getMyProfile(
            @AuthenticationPrincipal String userId) {
        return userProfileService.getMyProfile(
                Long.parseLong(userId));
    }
    @PatchMapping("/me")
@ResponseStatus(HttpStatus.OK)
public MeResponse updateMyProfile(
        @AuthenticationPrincipal String userId,
        @Valid @RequestBody UpdateProfileRequest request) {

    return userProfileService.updateMyProfile(
        Long.parseLong(userId),
        request
    );

}

@GetMapping("/discover")
public DiscoverUsersPageResponse discoverUsers(
        @AuthenticationPrincipal String userId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {

    if (page < 0 || size < 1 || size > 50) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Page must be non-negative and size must be between 1 and 50"
        );
    }

    return userDiscoveryService.discoverUsers(
        Long.parseLong(userId), page, size
    );
}


@PutMapping("/me/location")
@ResponseStatus(HttpStatus.OK)
public LocationSharingResponse updateMyLocation(
        @AuthenticationPrincipal String userId,
        @Valid @RequestBody UpdateLocationRequest request) {

    return userProfileService.updateMyLocation(
        Long.parseLong(userId),
        request
    );
}

@GetMapping("/discover/nearby")
public DiscoverNearbyUsersPageResponse discoverNearbyUsers(
        @AuthenticationPrincipal String userId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {

    if (page < 0 || size < 1 || size > 50) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Page must be non-negative and size must be between 1 and 50"
        );
    }

    return userDiscoveryService.discoverNearbyUsers(
        Long.parseLong(userId),
        page,
        size
    );
}

}