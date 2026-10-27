
package com.nearus.nearus_api.service;

import com.nearus.nearus_api.auth.entity.User;
import com.nearus.nearus_api.auth.repository.UserRepository;
import com.nearus.nearus_api.dto.MeResponse;
import com.nearus.nearus_api.dto.UpdateProfileRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.nearus.nearus_api.dto.UpdateLocationRequest;
import com.nearus.nearus_api.dto.LocationSharingResponse;

@Service
public class UserProfileService {

    private final UserRepository userRepository;

    public UserProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public MeResponse getMyProfile(Long userId) {
        User user = findUser(userId);
        return toResponse(user);
    }

    @Transactional
    public MeResponse updateMyProfile(
            Long userId,
            UpdateProfileRequest request) {

        if (request.nickname() == null
                && request.bio() == null
                && request.discoverable() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Provide at least one field to update"
            );
        }

        User user = findUser(userId);

        if (request.nickname() != null) {
            String nickname = request.nickname().trim();

            if (nickname.isBlank()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nickname cannot be blank"
                );
            }

            user.updateNickname(nickname);
        }

        if (request.bio() != null) {
            user.updateBio(request.bio().trim());
        }

        if (request.discoverable() != null) {
            user.setDiscoverable(request.discoverable());
        }

        User savedUser = userRepository.save(user);
        return toResponse(savedUser);
    }

@Transactional
public LocationSharingResponse updateMyLocation(
        Long userId,
        UpdateLocationRequest request) {

    User user = findUser(userId);

    if (!request.sharingEnabled()) {
        user.setLocationSharingEnabled(false);
        userRepository.save(user);

        return new LocationSharingResponse(
            false,
            "Location sharing disabled"
        );
    }

    if (!Boolean.TRUE.equals(user.isDiscoverable())) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Enable profile discovery before sharing your location"
        );
    }

    user.setLocationSharingEnabled(true);
    user.updateLocation(
        request.latitude(),
        request.longitude()
    );

    userRepository.save(user);

    return new LocationSharingResponse(
        true,
        "Location sharing enabled"
    );
}

    private User findUser(Long userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found"
            ));
    }

    private MeResponse toResponse(User user) {
        return new MeResponse(
            user.getId(),
            user.getNickname(),
            user.getEmail(),
            user.getBio(),
            user.isDiscoverable()
        );
    }
}
