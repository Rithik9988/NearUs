
package com.nearus.nearus_api.service;

import com.nearus.nearus_api.auth.entity.User;
import com.nearus.nearus_api.auth.repository.UserRepository;
import com.nearus.nearus_api.dto.DiscoverUsersPageResponse;
import com.nearus.nearus_api.service.UserDiscoveryService;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserDiscoveryServiceTest {

    private final UserRepository userRepository =
            mock(UserRepository.class);

    private final UserDiscoveryService discoveryService =
            new UserDiscoveryService(userRepository);

    @Test
    void shouldExcludeCurrentUserAndReturnOtherUsers() {
        Long currentUserId = 1L;
        int page = 0;
        int size = 20;

        User otherUser = mock(User.class);
        when(otherUser.getId()).thenReturn(2L);
        when(otherUser.getNickname()).thenReturn("alex");
        when(otherUser.getBio()).thenReturn("Coffee and travel");

        Page<User> userPage = new PageImpl<>(
                List.of(otherUser),
                PageRequest.of(page, size),
                1
        );

        when(userRepository.findDiscoverableUsersExcludingBlocked(
                currentUserId, PageRequest.of(page, size)))
                .thenReturn(userPage);

        DiscoverUsersPageResponse result =
                discoveryService.discoverUsers(currentUserId, page, size);

        verify(userRepository).findDiscoverableUsersExcludingBlocked(
                currentUserId, PageRequest.of(page, size));

assertEquals(1, result.users().size());
assertEquals(2L, result.users().get(0).id());
assertEquals(0, result.page());
assertEquals(20, result.size());
assertEquals(1L, result.totalElements());
assertEquals(1, result.totalPages());
    }

    
@Test
void shouldReturnCorrectPaginationMetadata() {
    Long currentUserId = 1L;
    int page = 1;
    int size = 2;

    User user = mock(User.class);
    when(user.getId()).thenReturn(3L);
    when(user.getNickname()).thenReturn("sam");
    when(user.getBio()).thenReturn("Music lover");

    Page<User> userPage = new PageImpl<>(
        List.of(user),
        PageRequest.of(page, size),
        5
    );

    when(userRepository.findDiscoverableUsersExcludingBlocked(
        currentUserId, PageRequest.of(page, size)
    )).thenReturn(userPage);

    DiscoverUsersPageResponse result =
        discoveryService.discoverUsers(currentUserId, page, size);

    assertEquals(1, result.page());
    assertEquals(2, result.size());
    assertEquals(5L, result.totalElements());
    assertEquals(3, result.totalPages());
}

@Test
void shouldReturnEmptyResultsWhenNoOtherUsersExist() {
    Long currentUserId = 1L;
    int page = 0;
    int size = 20;

    Page<User> emptyPage = new PageImpl<>(
        List.of(),
        PageRequest.of(page, size),
        0
    );

    when(userRepository.findDiscoverableUsersExcludingBlocked(
        currentUserId, PageRequest.of(page, size)
    )).thenReturn(emptyPage);

    DiscoverUsersPageResponse result =
        discoveryService.discoverUsers(currentUserId, page, size);

    assertEquals(0, result.users().size());
    assertEquals(0L, result.totalElements());
    assertEquals(0, result.totalPages());
}

}
