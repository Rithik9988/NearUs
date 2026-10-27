
package com.nearus.nearus_api.service;

import java.time.Instant;
import java.util.List;

import com.nearus.nearus_api.auth.entity.User;
import com.nearus.nearus_api.auth.repository.UserRepository;
import com.nearus.nearus_api.dto.DiscoverNearbyUserResponse;
import com.nearus.nearus_api.dto.DiscoverNearbyUsersPageResponse;
import com.nearus.nearus_api.dto.DiscoverUserResponse;
import com.nearus.nearus_api.dto.DiscoverUsersPageResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserDiscoveryService {

    private static final double MAX_RADIUS_METRES = 1000.0;
    private static final long LOCATION_FRESHNESS_SECONDS = 120;

    private final UserRepository userRepository;

    public UserDiscoveryService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Returns discoverable users, excluding the current user and
     * users blocked in either direction.
     */
    public DiscoverUsersPageResponse discoverUsers(
            Long currentUserId,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<User> userPage =
                userRepository.findDiscoverableUsersExcludingBlocked(
                        currentUserId,
                        pageable
                );

        List<DiscoverUserResponse> users = userPage.getContent()
                .stream()
                .map(user -> new DiscoverUserResponse(
                        user.getId(),
                        user.getNickname(),
                        user.getBio()
                ))
                .toList();

        return new DiscoverUsersPageResponse(
                users,
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalElements(),
                userPage.getTotalPages()
        );
    }

    /**
     * Returns eligible users within 1 km, ordered nearest first.
     * Filtering, distance ordering, and pagination happen in PostgreSQL.
     */
    public DiscoverNearbyUsersPageResponse discoverNearbyUsers(
            Long currentUserId,
            int page,
            int size) {

        // Reject invalid pagination before querying the database.
        if (page < 0 || size < 1 || size > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be non-negative and size must be between 1 and 50"
            );
        }

        // Load the authenticated user's profile.
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Current user was not found"
                ));

        // The current user must share a valid location to discover others.
        if (!currentUser.isLocationSharingEnabled()
                || currentUser.getLatitude() == null
                || currentUser.getLongitude() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enable location sharing and update your location first"
            );
        }

        double currentLatitude = currentUser.getLatitude();
        double currentLongitude = currentUser.getLongitude();

        // Only consider other users whose location was updated recently.
        Instant cutoff = Instant.now()
                .minusSeconds(LOCATION_FRESHNESS_SECONDS);

        Pageable pageable = PageRequest.of(page, size);

        // The repository filters to 1 km and orders by actual distance
        // before applying pagination.
        Page<User> userPage =
                userRepository.findNearbyDiscoverableUsersExcludingBlocked(
                        currentUserId,
                        currentLatitude,
                        currentLongitude,
                        cutoff,
                        MAX_RADIUS_METRES,
                        pageable
                );

        // Return approximate coordinates and a distance band,
        // never the other user's exact stored coordinates.
        List<DiscoverNearbyUserResponse> users = userPage.getContent()
                .stream()
                .map(user -> {
                    Double latitude = user.getLatitude();
                    Double longitude = user.getLongitude();

                    String distanceBand = getDistanceBand(
                            currentLatitude,
                            currentLongitude,
                            latitude,
                            longitude
                    );

                    Double approximateLatitude = null;
                    Double approximateLongitude = null;

                    if (latitude != null && longitude != null) {
                        approximateLatitude =
                                approximateCoordinate(latitude);
                        approximateLongitude =
                                approximateCoordinate(longitude);
                    }

                    return new DiscoverNearbyUserResponse(
                            user.getId(),
                            user.getNickname(),
                            user.getBio(),
                            distanceBand,
                            approximateLatitude,
                            approximateLongitude
                    );
                })
                .toList();

        return new DiscoverNearbyUsersPageResponse(
                users,
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalElements(),
                userPage.getTotalPages()
        );
    }

    /**
     * Coarsens coordinates to a grid of about 300 m per latitude step.
     * Longitude spacing varies with latitude, so this is approximate,
     * not a strict privacy boundary.
     */
    private double approximateCoordinate(double coordinate) {
        double gridStep = 0.003;
        return Math.round(coordinate / gridStep) * gridStep;
    }

    private String getDistanceBand(
            double latitude1,
            double longitude1,
            Double latitude2,
            Double longitude2) {

        if (latitude2 == null || longitude2 == null) {
            return "DISTANCE_UNAVAILABLE";
        }

        double distanceMeters = calculateDistanceMeters(
                latitude1,
                longitude1,
                latitude2,
                longitude2
        );

        if (distanceMeters <= 300) {
            return "WITHIN_300M";
        }

        if (distanceMeters <= 600) {
            return "300_TO_600M";
        }

        if (distanceMeters <= 1000) {
            return "600M_TO_1KM";
        }

        return "OVER_1KM";
    }

    private double calculateDistanceMeters(
            double latitude1,
            double longitude1,
            double latitude2,
            double longitude2) {

        double earthRadiusMeters = 6_371_000.0;

        double lat1 = Math.toRadians(latitude1);
        double lat2 = Math.toRadians(latitude2);
        double deltaLat = Math.toRadians(latitude2 - latitude1);
        double deltaLon = Math.toRadians(longitude2 - longitude1);

        double a = Math.sin(deltaLat / 2)
                * Math.sin(deltaLat / 2)
                + Math.cos(lat1)
                * Math.cos(lat2)
                * Math.sin(deltaLon / 2)
                * Math.sin(deltaLon / 2);

        // Clamp for numerical safety with floating-point calculations.
        a = Math.max(0.0, Math.min(1.0, a));

        double centralAngle = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return earthRadiusMeters * centralAngle;
    }
}
