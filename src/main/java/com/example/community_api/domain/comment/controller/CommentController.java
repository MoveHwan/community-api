package com.example.community_api.domain.comment.controller;

import com.example.community_api.domain.comment.dto.CommentCreateRequest;
import com.example.community_api.domain.comment.dto.CommentPageResponse;
import com.example.community_api.domain.comment.dto.CommentResponse;
import com.example.community_api.domain.comment.dto.CommentUpdateRequest;
import com.example.community_api.domain.comment.service.CommentService;
import com.example.community_api.domain.user.entity.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "댓글", description = "댓글 생성, 조회, 수정, 삭제 API")
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/posts/{postId}/comments")
    @Operation(
            summary = "댓글 작성",
            description = "로그인한 사용자가 특정 게시글에 댓글을 작성합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<CommentResponse> create(
            @PathVariable Long postId,
            @Valid @RequestBody CommentCreateRequest request,
            @AuthenticationPrincipal User user
    ) {
        CommentResponse response = commentService.create(postId, request, user);

        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/posts/{postId}/comments")
    @Operation(
            summary = "댓글 목록 조회",
            description = "특정 게시글의 댓글을 페이지 단위로 조회합니다. 최신 작성순으로 정렬됩니다."
    )
    public ResponseEntity<CommentPageResponse> findAll(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        CommentPageResponse response = commentService.findAll(postId, pageable);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/comments/{commentId}")
    @Operation(
            summary = "댓글 수정",
            description = "로그인한 사용자가 자신의 댓글을 수정합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<CommentResponse> update(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateRequest request,
            @AuthenticationPrincipal User user
    ) {
        CommentResponse response = commentService.update(commentId, request, user);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/comments/{commentId}")
    @Operation(
            summary = "댓글 삭제",
            description = "로그인한 사용자가 자신의 댓글을 삭제합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<Void> delete(
            @PathVariable Long commentId,
            @AuthenticationPrincipal User user
    ) {
        commentService.delete(commentId, user);

        return ResponseEntity.noContent().build();
    }
}