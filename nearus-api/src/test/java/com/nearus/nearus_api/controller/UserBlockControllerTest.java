
package com.nearus.nearus_api.controller;

import com.nearus.nearus_api.service.UserBlockService;
import com.nearus.nearus_api.service.JwtService;
import org.junit.jupiter.api.BeforeEach;

import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@AutoConfigureMockMvc
class UserBlockControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserBlockService userBlockService;

    @BeforeEach
void setUp() {
    when(jwtService.isValid("valid-test-token")).thenReturn(true);
    when(jwtService.extractUserId("valid-test-token")).thenReturn("1");
}
    @Test
    void shouldBlockUser() throws Exception {
        mockMvc.perform(post("/api/v1/users/2/block")
                .header("Authorization", "Bearer valid-test-token"))
            .andExpect(status().isNoContent());

            verify(userBlockService).blockUser(1L, 2L);
    }
    @Test
    void shouldUnblockUser() throws Exception {
        mockMvc.perform(delete("/api/v1/users/2/block")
                .header("Authorization", "Bearer valid-test-token"))
            .andExpect(status().isNoContent());

              verify(userBlockService).unblockUser(1L, 2L);
    }

    @Test
    void shouldRejectUnauthenticatedBlockRequest() throws Exception {
        mockMvc.perform(post("/api/v1/users/2/block"))
            .andExpect(status().isUnauthorized());
    }



@Test
void shouldRejectSelfBlocking() throws Exception {
    doThrow(new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "You cannot block yourself"
    )).when(userBlockService).blockUser(1L, 1L);

    mockMvc.perform(post("/api/v1/users/1/block")
            .header("Authorization", "Bearer valid-test-token"))
        .andExpect(status().isBadRequest());
}


@Test
void shouldReturnNotFoundWhenBlockingNonexistentUser() throws Exception {
    doThrow(new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "User not found"
    )).when(userBlockService).blockUser(1L, 999L);

    mockMvc.perform(post("/api/v1/users/999/block")
            .header("Authorization", "Bearer valid-test-token"))
        .andExpect(status().isNotFound());
}


}
