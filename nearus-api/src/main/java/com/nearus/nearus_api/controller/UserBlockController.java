
package com.nearus.nearus_api.controller;

import com.nearus.nearus_api.service.UserBlockService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/users")
public class UserBlockController {

    private final UserBlockService userBlockService;

    public UserBlockController(UserBlockService userBlockService) {
        this.userBlockService = userBlockService;
    }

    @PostMapping("/{userId}/block")
    public org.springframework.http.ResponseEntity<Void> blockUser(
            @AuthenticationPrincipal String currentUserId,
            @PathVariable Long userId) {

        userBlockService.blockUser(
            getCurrentUserId(currentUserId), userId);

        return org.springframework.http.ResponseEntity
            .status(HttpStatus.NO_CONTENT)
            .build();
    }

    @DeleteMapping("/{userId}/block")
    public org.springframework.http.ResponseEntity<Void> unblockUser(
            @AuthenticationPrincipal String currentUserId,
            @PathVariable Long userId) {

        userBlockService.unblockUser(
            getCurrentUserId(currentUserId), userId);

        return org.springframework.http.ResponseEntity
            .noContent()
            .build();
    }

    private Long getCurrentUserId(String currentUserId) {
        if (currentUserId == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        try {
            return Long.parseLong(currentUserId);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Invalid authenticated user");
        }
    }
}
