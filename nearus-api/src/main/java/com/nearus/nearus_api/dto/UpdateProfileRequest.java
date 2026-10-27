
package com.nearus.nearus_api.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(max = 30, message = "Nickname cannot exceed 30 characters")
    String nickname,

    @Size(max = 300, message = "Bio cannot exceed 300 characters")
    String bio,

    Boolean discoverable
) {}
