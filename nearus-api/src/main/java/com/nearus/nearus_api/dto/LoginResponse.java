
package com.nearus.nearus_api.dto;

public record LoginResponse(
    String message,
    String nickname,
    String token,
    String tokenType
) {}
