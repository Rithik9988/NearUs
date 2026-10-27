
package com.nearus.nearus_api.service;

import com.nearus.nearus_api.auth.entity.User;
import com.nearus.nearus_api.auth.repository.UserRepository;
import com.nearus.nearus_api.dto.MeResponse;
import com.nearus.nearus_api.dto.UpdateProfileRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserProfileService userProfileService;

    @Test
    void shouldHideProfileWhenDiscoverabilityIsDisabled() {
        User user = new User(
            "alex", "alex@example.com", "hashed-password");

        when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        MeResponse response = userProfileService.updateMyProfile(
            1L, new UpdateProfileRequest(null, null, false));

        assertFalse(response.discoverable());
        assertFalse(user.isDiscoverable());

        verify(userRepository).save(user);
    }

    @Test
    void shouldPreserveDiscoverabilityWhenOnlyBioChanges() {
        User user = new User(
            "alex", "alex@example.com", "hashed-password");

        when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        MeResponse response = userProfileService.updateMyProfile(
            1L, new UpdateProfileRequest(null, "Hello!", null));

        assertTrue(response.discoverable());
        assertEquals("Hello!", response.bio());
    }

    @Test
    void shouldRejectAnEmptyUpdate() {
        assertThrows(
            ResponseStatusException.class,
            () -> userProfileService.updateMyProfile(
                1L, new UpdateProfileRequest(null, null, null))
        );

        verifyNoInteractions(userRepository);
    }
    
@Test
void shouldRejectBlankNickname() {
    User user = new User(
        "alex", "alex@example.com", "hashed-password");

    when(userRepository.findById(1L))
        .thenReturn(Optional.of(user));

    ResponseStatusException exception = assertThrows(
        ResponseStatusException.class,
        () -> userProfileService.updateMyProfile(
            1L, new UpdateProfileRequest("   ", null, null))
    );

    assertEquals(400, exception.getStatusCode().value());
    assertEquals("alex", user.getNickname());

    verify(userRepository, never()).save(any(User.class));
}

@Test
void shouldUpdateNicknameWhenValid() {
    User user = new User(
        "alex", "alex@example.com", "hashed-password");

    when(userRepository.findById(1L))
        .thenReturn(Optional.of(user));
    when(userRepository.save(any(User.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    MeResponse response = userProfileService.updateMyProfile(
        1L, new UpdateProfileRequest("  Batman 🦇  ", null, null));

    assertEquals("Batman 🦇", response.nickname());
    assertEquals("Batman 🦇", user.getNickname());

    verify(userRepository).save(user);
}

}
