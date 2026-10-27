package com.nearus.nearus_api.controller;



import com.nearus.nearus_api.controller.UserController;
import com.nearus.nearus_api.service.UserDiscoveryService;
import com.nearus.nearus_api.service.UserProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import org.springframework.http.HttpStatus;

class UserDiscoveryControllerTest {

    private final UserDiscoveryService discoveryService =
            mock(UserDiscoveryService.class);

    private final UserProfileService profileService =
            mock(UserProfileService.class);

    private final UserController controller =
            new UserController(profileService, discoveryService);

    @Test
    void negativePageShouldReturnBadRequest() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.discoverUsers("1", -1, 20)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void pageSizeAbove50ShouldReturnBadRequest() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.discoverUsers("1", 0, 51)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}
