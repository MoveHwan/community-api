package com.example.community_api.domain.comment.service;

import com.example.community_api.domain.comment.dto.CommentCreateRequest;
import com.example.community_api.domain.comment.dto.CommentPageResponse;
import com.example.community_api.domain.comment.dto.CommentResponse;
import com.example.community_api.domain.comment.dto.CommentUpdateRequest;
import com.example.community_api.domain.comment.entity.Comment;
import com.example.community_api.domain.comment.repository.CommentRepository;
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
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    // 댓글 작성
    @Transactional
    public CommentResponse create(
            Long postId,
            CommentCreateRequest request,
            User author
    ) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));

        Comment comment = Comment.create(
                request.content(),
                author,
                post
        );

        Comment savedComment = commentRepository.save(comment);

        return CommentResponse.from(savedComment);
    }

    // 특정 게시글의 댓글 목록 조회
    @Transactional(readOnly = true)
    public CommentPageResponse findAll(
            Long postId,
            Pageable pageable
    ) {
        if (!postRepository.existsById(postId)) {
            throw new BusinessException(ErrorCode.POST_NOT_FOUND);
        }

        Page<Comment> comments = commentRepository.findAllByPostIdWithAuthor(postId, pageable);

        return CommentPageResponse.from(comments);
    }

    // 댓글 수정
    @Transactional
    public CommentResponse update(
            Long commentId,
            CommentUpdateRequest request,
            User user
    ) {
        Comment comment = findCommentAndValidateAuthor(commentId, user);

        comment.updateContent(request.content());

        return CommentResponse.from(comment);
    }

    // 댓글 삭제
    @Transactional
    public void delete(Long commentId, User user) {
        Comment comment = findCommentAndValidateAuthor(commentId, user);

        commentRepository.delete(comment);
    }

    // 댓글 조회 및 작성자 권한 검증
    private Comment findCommentAndValidateAuthor(
            Long commentId,
            User user
    ) {
        Comment comment = commentRepository.findByIdWithAuthor(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));

        if (!comment.getAuthor().getId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        return comment;
    }
}