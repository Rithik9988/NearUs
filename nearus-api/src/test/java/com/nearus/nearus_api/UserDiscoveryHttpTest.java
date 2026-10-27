
package com.nearus.nearus_api;
import com.nearus.nearus_api.dto.MeResponse;
import com.nearus.nearus_api.dto.UpdateProfileRequest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import com.nearus.nearus_api.controller.UserController;
import com.nearus.nearus_api.service.JwtService;
import com.nearus.nearus_api.service.UserDiscoveryService;
import com.nearus.nearus_api.service.UserProfileService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nearus.nearus_api.dto.DiscoverUserResponse;
import com.nearus.nearus_api.dto.DiscoverUsersPageResponse;
import java.util.List;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc

class UserDiscoveryHttpTest {

    @MockitoBean
private UserDiscoveryService userDiscoveryService;
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;
@MockitoBean 
private UserProfileService userProfileService;
    @BeforeEach
    void setUp() {
        when(jwtService.isValid("valid-test-token")).thenReturn(true);
        when(jwtService.extractUserId("valid-test-token")).thenReturn("1");
    }



    @Test
    void invalidPaginationShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/users/discover")
                        .header("Authorization", "Bearer valid-test-token")
                        .param("page", "-1")
                        .param("size", "20"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pageSizeAbove50ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/users/discover")
                        .header("Authorization", "Bearer valid-test-token")
                        .param("page", "0")
                        .param("size", "51"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unauthenticatedRequestShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/users/discover"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidJwtShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/users/discover")
                        .header("Authorization", "Bearer invalid.token.here"))
                .andExpect(status().isUnauthorized());
    }
    
@Test
void shouldHideMyProfileThroughHttpApi() throws Exception {
    when(userProfileService.updateMyProfile(
            eq(1L), any(UpdateProfileRequest.class)))
        .thenReturn(new MeResponse(
            1L, "alex", "alex@example.com", null, false));

    mockMvc.perform(patch("/api/v1/users/me")
            .header("Authorization", "Bearer valid-test-token")
            .contentType(APPLICATION_JSON)
            .content("""
                {
                    "discoverable": false
                }
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.discoverable").value(false));

    verify(userProfileService).updateMyProfile(
        eq(1L), any(UpdateProfileRequest.class));
}

@Test
void shouldReturnUpdatedDiscoverabilityInMyProfile() throws Exception {
    when(userProfileService.getMyProfile(1L))
        .thenReturn(new MeResponse(
            1L, "alex", "alex@example.com", null, false));

    mockMvc.perform(get("/api/v1/users/me")
            .header("Authorization", "Bearer valid-test-token"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.discoverable").value(false));
}


@Test
void emptyBearerTokenShouldReturnUnauthorized() throws Exception {
    mockMvc.perform(get("/api/v1/users/discover")
            .header("Authorization", "Bearer "))
        .andExpect(status().isUnauthorized());
}

@Test
void shouldUseAuthenticatedUserIdWhenGettingMyProfile() throws Exception {
    when(userProfileService.getMyProfile(1L))
        .thenReturn(new MeResponse(
            1L, "alex", "alex@example.com", null, true));

    mockMvc.perform(get("/api/v1/users/me")
            .header("Authorization", "Bearer valid-test-token"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1));

    verify(userProfileService).getMyProfile(1L);
}


@Test
void shouldExposeOnlyPublicFieldsInDiscoveryResponse() throws Exception {
    DiscoverUserResponse publicUser =
        new DiscoverUserResponse(2L, "alex", "Hello there");

    DiscoverUsersPageResponse response =
        new DiscoverUsersPageResponse(
            List.of(publicUser), 0, 20, 1L, 1
        );

    when(userDiscoveryService.discoverUsers(1L, 0, 20))
        .thenReturn(response);

    mockMvc.perform(get("/api/v1/users/discover")
            .header("Authorization", "Bearer valid-test-token")
            .param("page", "0")
            .param("size", "20"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.users[0].id").value(2))
        .andExpect(jsonPath("$.users[0].nickname").value("alex"))
        .andExpect(jsonPath("$.users[0].bio").value("Hello there"))
        .andExpect(jsonPath("$.users[0].email").doesNotExist())
        .andExpect(jsonPath("$.users[0].passwordHash").doesNotExist());
}


}
