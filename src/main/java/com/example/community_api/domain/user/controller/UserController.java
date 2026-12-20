package com.example.community_api.domain.user.controller;

import com.example.community_api.domain.user.dto.UserResponse;
import com.example.community_api.domain.user.dto.UserUpdateRequest;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "사용자", description = "사용자 정보 및 회원 관리 API")
public class UserController {

    private final UserService userService;

    // 내 정보 조회
    @GetMapping("/me")
    @Operation(
            summary = "내 정보 조회",
            description = "JWT 인증을 통해 현재 로그인한 사용자의 정보를 조회합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<UserResponse> getMyInfo(@AuthenticationPrincipal User user) {
        UserResponse response = UserResponse.from(user);

        return ResponseEntity.ok(response);
    }

    // 내 정보 수정
    @PatchMapping("/me")
    @Operation(
            summary = "내 정보 수정",
            description = "현재 로그인한 사용자의 이메일 또는 닉네임을 수정합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<UserResponse> updateMyInfo(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        UserResponse response = userService.updateProfile(user.getId(), request);

        return ResponseEntity.ok(response);
    }

    // 회원 탈퇴
    @DeleteMapping("/me")
    @Operation(
            summary = "회원 탈퇴",
            description = "현재 로그인한 사용자의 계정을 탈퇴 처리합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<Void> withdraw(@AuthenticationPrincipal User user) {
        userService.withdraw(user.getId());

        return ResponseEntity.noContent().build();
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

    // 회원 정지
    @PatchMapping("/{userId}/suspend")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "회원 정지",
            description = "ADMIN 권한으로 특정 회원을 정지합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<UserResponse> suspend(@PathVariable Long userId) {
        UserResponse response = userService.suspend(userId);

        return ResponseEntity.ok(response);
    }

    // 회원 활성화
    @PatchMapping("/{userId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "회원 활성화",
            description = "ADMIN 권한으로 정지된 회원을 다시 활성화합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<UserResponse> activate(@PathVariable Long userId) {
        UserResponse response = userService.activate(userId);

        return ResponseEntity.ok(response);
    }
}