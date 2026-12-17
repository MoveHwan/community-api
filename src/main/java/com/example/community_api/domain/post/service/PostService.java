package com.example.community_api.domain.post.service;

import com.example.community_api.domain.post.dto.PostCreateRequest;
import com.example.community_api.domain.post.dto.PostPageResponse;
import com.example.community_api.domain.post.dto.PostResponse;
import com.example.community_api.domain.post.dto.PostUpdateRequest;
import com.example.community_api.domain.post.entity.Post;
import com.example.community_api.domain.post.repository.PostRepository;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.global.exception.BusinessException;
import com.example.community_api.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;

    @Transactional
    public PostResponse create(PostCreateRequest request, User author) {
        Post post = Post.create(
                request.title(),
                request.content(),
                author
        );

        Post savedPost = postRepository.save(post);

        return PostResponse.from(savedPost);
    }

    @Transactional(readOnly = true)
    public PostPageResponse findAll(Pageable pageable) {
        Page<Post> posts = postRepository.findAllWithAuthor(pageable);

        return PostPageResponse.from(posts);
    }

    @Transactional(readOnly = true)
    public PostResponse findById(Long postId) {
        Post post = postRepository.findByIdWithAuthor(postId)
                .orElseThrow(() ->
                        new BusinessException(ErrorCode.POST_NOT_FOUND)
                );

        return PostResponse.from(post);
    }

    @Transactional
    public PostResponse update(
            Long postId,
            PostUpdateRequest request,
            User user
    ) {
        Post post = findPostAndValidateAuthor(postId, user);

        post.update(request.title(), request.content());

        return PostResponse.from(post);
    }

    @Transactional
    public void delete(Long postId, User user) {
        Post post = findPostAndValidateAuthor(postId, user);

        postRepository.delete(post);
    }

    private Post findPostAndValidateAuthor(Long postId, User user) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new BusinessException(ErrorCode.POST_NOT_FOUND)
                );

        if (!post.getAuthor().getId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        return post;
    }
}
