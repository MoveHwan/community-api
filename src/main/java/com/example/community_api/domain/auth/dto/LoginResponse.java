package com.example.community_api.domain.auth.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
)
{
}
