package com.example.community_api.domain.user.dto;

import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.entity.UserRole;
import com.example.community_api.domain.user.entity.UserStatus;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String nickname,
        UserRole role,
        UserStatus status,
        Instant createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}