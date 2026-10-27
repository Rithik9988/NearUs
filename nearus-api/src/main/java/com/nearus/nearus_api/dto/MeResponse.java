
package com.nearus.nearus_api.dto;

public record MeResponse(
    Long id,
    String nickname,
    String email,
    String bio,
    boolean discoverable
) {}
