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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private CommentService commentService;

    private User author;
    private User otherUser;
    private Post post;

    @BeforeEach
    void setUp() {
        author = mock(User.class);
        otherUser = mock(User.class);
        post = mock(Post.class);
    }

    @Test
    void 댓글_작성_성공() {
        // given
        Long postId = 5L;

        CommentCreateRequest request =  new CommentCreateRequest("댓글 테스트");

        when(author.getId()).thenReturn(1L);
        when(author.getNickname()).thenReturn("tester");
        when(post.getId()).thenReturn(5L);

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));

        when(commentRepository.save(any(Comment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        CommentResponse response = commentService.create(postId, request, author);

        // then
        assertThat(response.content()).isEqualTo("댓글 테스트");
        assertThat(response.postId()).isEqualTo(5L);
        assertThat(response.authorId()).isEqualTo(1L);
        assertThat(response.authorNickname()).isEqualTo("tester");

        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void 존재하지_않는_게시글에_댓글_작성_실패() {
        // given
        Long postId = 999L;

        when(postRepository.findById(postId)).thenReturn(Optional.empty());

        CommentCreateRequest request = new CommentCreateRequest("댓글 테스트");

        // when & then
        assertThatThrownBy(() ->
                commentService.create(postId, request, author)
        ).isInstanceOfSatisfying(BusinessException.class, exception ->
                assertThat(exception.getErrorCode())
                        .isEqualTo(ErrorCode.POST_NOT_FOUND)
        );

        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void 댓글_목록_조회_성공() {
        // given
        Long postId = 5L;
        PageRequest pageable = PageRequest.of(0, 10);

        Comment comment = Comment.create(
                "댓글 테스트",
                author,
                post
        );

        when(postRepository.existsById(postId)).thenReturn(true);

        when(commentRepository.findAllByPostIdWithAuthor(postId, pageable))
                .thenReturn(new PageImpl<>(List.of(comment), pageable, 1));

        // when
        CommentPageResponse response = commentService.findAll(postId, pageable);

        // then
        assertThat(response.content()).hasSize(1);
        assertThat(response.content().get(0).content()).isEqualTo("댓글 테스트");
        assertThat(response.totalElements()).isEqualTo(1);
        assertThat(response.page()).isZero();
    }

    @Test
    void 존재하지_않는_게시글의_댓글_조회_실패() {
        // given
        Long postId = 999L;
        PageRequest pageable = PageRequest.of(0, 10);

        when(postRepository.existsById(postId)).thenReturn(false);

        // when & then
        assertThatThrownBy(() ->
                commentService.findAll(postId, pageable)
        ).isInstanceOfSatisfying(BusinessException.class, exception ->
                assertThat(exception.getErrorCode())
                        .isEqualTo(ErrorCode.POST_NOT_FOUND)
        );

        verify(commentRepository, never()).findAllByPostIdWithAuthor(anyLong(), any());
    }

    @Test
    void 댓글_수정_성공() {
        // given
        Long commentId = 10L;

        when(author.getId()).thenReturn(1L);
        when(author.getNickname()).thenReturn("tester");

        Comment comment = Comment.create(
                "수정 전 댓글",
                author,
                post
        );

        when(commentRepository.findByIdWithAuthor(commentId)).thenReturn(Optional.of(comment));

        CommentUpdateRequest request = new CommentUpdateRequest("수정 후 댓글");

        // when
        CommentResponse response = commentService.update(commentId, request, author);

        // then
        assertThat(response.content()).isEqualTo("수정 후 댓글");

        verify(commentRepository).findByIdWithAuthor(commentId);
    }

    @Test
    void 다른_사용자의_댓글_수정_실패() {
        // given
        Long commentId = 10L;

        when(author.getId()).thenReturn(1L);
        when(otherUser.getId()).thenReturn(2L);

        Comment comment = Comment.create(
                "원래 댓글",
                author,
                post
        );

        when(commentRepository.findByIdWithAuthor(commentId))
                .thenReturn(Optional.of(comment));

        CommentUpdateRequest request =
                new CommentUpdateRequest("수정 시도");

        // when & then
        assertThatThrownBy(() ->
                commentService.update(commentId, request, otherUser)
        ).isInstanceOfSatisfying(BusinessException.class, exception ->
                assertThat(exception.getErrorCode())
                        .isEqualTo(ErrorCode.FORBIDDEN)
        );

        // 기존 댓글 내용이 변경되지 않았는지 확인
        assertThat(comment.getContent()).isEqualTo("원래 댓글");

        // 댓글 수정 과정에서 삭제가 발생하지 않았는지 확인
        verify(commentRepository, never()).delete(any(Comment.class));
    }

    @Test
    void 댓글_삭제_성공() {
        // given
        Long commentId = 10L;

        when(author.getId()).thenReturn(1L);

        Comment comment = Comment.create(
                "삭제할 댓글",
                author,
                post
        );

        when(commentRepository.findByIdWithAuthor(commentId)).thenReturn(Optional.of(comment));

        // when
        commentService.delete(commentId, author);

        // then
        verify(commentRepository).delete(comment);
    }

    @Test
    void 다른_사용자의_댓글_삭제_실패() {
        // given
        Long commentId = 10L;

        when(author.getId()).thenReturn(1L);
        when(otherUser.getId()).thenReturn(2L);

        Comment comment = Comment.create(
                "삭제할 수 없는 댓글",
                author,
                post
        );

        when(commentRepository.findByIdWithAuthor(commentId)).thenReturn(Optional.of(comment));

        // when & then
        assertThatThrownBy(() ->
                commentService.delete(commentId, otherUser)
        ).isInstanceOfSatisfying(BusinessException.class, exception ->
                assertThat(exception.getErrorCode())
                        .isEqualTo(ErrorCode.FORBIDDEN)
        );

        verify(commentRepository, never()).delete(any(Comment.class));
    }

    @Test
    void 존재하지_않는_댓글_수정_실패() {
        // given
        Long commentId = 999L;

        when(commentRepository.findByIdWithAuthor(commentId))
                .thenReturn(Optional.empty());

        CommentUpdateRequest request =
                new CommentUpdateRequest("수정할 댓글");

        // when & then
        assertThatThrownBy(() ->
                commentService.update(commentId, request, author)
        ).isInstanceOfSatisfying(BusinessException.class, exception ->
                assertThat(exception.getErrorCode())
                        .isEqualTo(ErrorCode.COMMENT_NOT_FOUND)
        );

        verify(commentRepository).findByIdWithAuthor(commentId);
        verify(commentRepository, never()).delete(any(Comment.class));
    }

    @Test
    void 존재하지_않는_댓글_삭제_실패() {
        // given
        Long commentId = 999L;

        when(commentRepository.findByIdWithAuthor(commentId))
                .thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() ->
                commentService.delete(commentId, author)
        ).isInstanceOfSatisfying(BusinessException.class, exception ->
                assertThat(exception.getErrorCode())
                        .isEqualTo(ErrorCode.COMMENT_NOT_FOUND)
        );

        verify(commentRepository).findByIdWithAuthor(commentId);
        verify(commentRepository, never()).delete(any(Comment.class));
    }
}
