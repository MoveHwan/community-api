package com.example.community_api.domain.comment.dto;

import com.example.community_api.domain.comment.entity.Comment;
import org.springframework.data.domain.Page;

import java.util.List;

public record CommentPageResponse(

        List<CommentResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last

) {

    public static CommentPageResponse from(Page<Comment> comments) {
        return new CommentPageResponse(
                comments.getContent()
                        .stream()
                        .map(CommentResponse::from)
                        .toList(),
                comments.getNumber(),
                comments.getSize(),
                comments.getTotalElements(),
                comments.getTotalPages(),
                comments.isFirst(),
                comments.isLast()
        );
    }
}