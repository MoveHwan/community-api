package com.example.community_api.domain.comment.dto;

import com.example.community_api.domain.comment.entity.Comment;

import java.time.Instant;

public record CommentResponse(

        Long id,
        String content,
        Long postId,
        Long authorId,
        String authorNickname,
        Instant createdAt,
        Instant updatedAt

) {

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getPost().getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getNickname(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }
}