package com.nearus.nearus_api.service;

import com.nearus.nearus_api.auth.entity.UserBlock;
import com.nearus.nearus_api.auth.repository.UserBlockRepository;
import com.nearus.nearus_api.auth.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserBlockServiceTest {

    @Mock
    private UserBlockRepository userBlockRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserBlockService userBlockService;

    @Test
    void shouldSaveBlockWhenUsersExist() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(userRepository.existsById(2L)).thenReturn(true);
        when(userBlockRepository
                .existsByIdBlockerIdAndIdBlockedId(1L, 2L))
                .thenReturn(false);

        userBlockService.blockUser(1L, 2L);

        verify(userBlockRepository)
            .save(any(UserBlock.class));
    }

    @Test
    void shouldNotSaveDuplicateBlock() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(userRepository.existsById(2L)).thenReturn(true);
        when(userBlockRepository
                .existsByIdBlockerIdAndIdBlockedId(1L, 2L))
                .thenReturn(true);

        userBlockService.blockUser(1L, 2L);

        verify(userBlockRepository, never())
            .save(any(UserBlock.class));
    }

    @Test
    void shouldRejectSelfBlocking() {
        assertThrows(
            ResponseStatusException.class,
            () -> userBlockService.blockUser(1L, 1L)
        );

        verifyNoInteractions(userRepository, userBlockRepository);
    }

    @Test
    void shouldRejectMissingUser() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(userRepository.existsById(999L)).thenReturn(false);

        assertThrows(
            ResponseStatusException.class,
            () -> userBlockService.blockUser(1L, 999L)
        );

        verify(userBlockRepository, never())
            .save(any(UserBlock.class));
    }

    @Test
    void shouldDeleteBlockWhenUnblocking() {
        userBlockService.unblockUser(1L, 2L);

        verify(userBlockRepository)
            .deleteByIdBlockerIdAndIdBlockedId(1L, 2L);
    }

    
@Test
void shouldAllowUnblockingWhenBlockDoesNotExist() {
    when(userBlockRepository
            .deleteByIdBlockerIdAndIdBlockedId(1L, 2L))
            .thenReturn(0L);

    userBlockService.unblockUser(1L, 2L);

    verify(userBlockRepository)
            .deleteByIdBlockerIdAndIdBlockedId(1L, 2L);

    verify(userBlockRepository, never())
            .save(any(UserBlock.class));
}

}