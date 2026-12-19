package com.example.community_api.domain.user.controller;

import com.example.community_api.domain.user.dto.UserResponse;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "사용자", description = "사용자 정보 조회 API")
public class UserController {

    private final UserService userService;

    // 내 정보 조회
    @GetMapping("/me")
    @Operation(
            summary = "내 정보 조회",
            description = "JWT 인증을 통해 현재 로그인한 사용자의 정보를 조회합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<UserResponse> getMyInfo(
            @AuthenticationPrincipal User user
    ) {
        UserResponse response = UserResponse.from(user);

        return ResponseEntity.ok(response);
    }

    // 관리자 전체 회원 조회
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "전체 회원 조회",
            description = "ADMIN 권한을 가진 사용자만 전체 회원 목록을 조회할 수 있습니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<List<UserResponse>> findAll() {
        List<UserResponse> response = userService.findAll();

        return ResponseEntity.ok(response);
    }
}