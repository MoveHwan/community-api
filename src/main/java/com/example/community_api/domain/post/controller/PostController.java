package com.example.community_api.domain.post.controller;

import com.example.community_api.domain.post.dto.PostCreateRequest;
import com.example.community_api.domain.post.dto.PostPageResponse;
import com.example.community_api.domain.post.dto.PostResponse;
import com.example.community_api.domain.post.dto.PostUpdateRequest;
import com.example.community_api.domain.post.service.PostService;
import com.example.community_api.domain.user.entity.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
@Tag(name = "게시글", description = "게시글 생성, 조회, 수정, 삭제 API")
public class PostController {

    private final PostService postService;

    @PostMapping
    @Operation(
            summary = "게시글 작성",
            description = "로그인한 사용자가 새로운 게시글을 작성합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<PostResponse> create(
            @Valid @RequestBody PostCreateRequest request,
            @AuthenticationPrincipal User user
    ) {
        PostResponse response = postService.create(request, user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    @Operation(
            summary = "게시글 목록 조회",
            description = "게시글 목록을 페이지 단위로 조회합니다. 최신 작성순으로 정렬됩니다."
    )
    public ResponseEntity<PostPageResponse> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        PostPageResponse response = postService.findAll(pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{postId}")
    @Operation(
            summary = "게시글 상세 조회",
            description = "게시글 ID를 사용하여 특정 게시글을 조회합니다."
    )
    public ResponseEntity<PostResponse> findById(
            @PathVariable Long postId
    ) {
        PostResponse response = postService.findById(postId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{postId}")
    @Operation(
            summary = "게시글 수정",
            description = "로그인한 사용자가 자신의 게시글을 수정합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<PostResponse> update(
            @PathVariable Long postId,
            @Valid @RequestBody PostUpdateRequest request,
            @AuthenticationPrincipal User user
    ) {
        PostResponse response = postService.update(postId, request, user);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{postId}")
    @Operation(
            summary = "게시글 삭제",
            description = "로그인한 사용자가 자신의 게시글을 삭제합니다.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    public ResponseEntity<Void> delete(
            @PathVariable Long postId,
            @AuthenticationPrincipal User user
    ) {
        postService.delete(postId, user);

        return ResponseEntity.noContent().build();
    }
}