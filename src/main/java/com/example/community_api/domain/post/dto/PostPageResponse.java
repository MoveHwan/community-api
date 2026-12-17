package com.example.community_api.domain.post.dto;

import com.example.community_api.domain.post.entity.Post;
import org.springframework.data.domain.Page;

import java.util.List;

public record PostPageResponse(
        List<PostResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {

    public static PostPageResponse from(Page<Post> posts) {
        return new PostPageResponse(
                posts.getContent()
                        .stream()
                        .map(PostResponse::from)
                        .toList(),
                posts.getNumber(),
                posts.getSize(),
                posts.getTotalElements(),
                posts.getTotalPages(),
                posts.isFirst(),
                posts.isLast()
        );
    }
}
