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
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

    @Test
    void 게시글_작성_성공() {
        // given
        User author = mock(User.class);

        when(author.getId()).thenReturn(1L);
        when(author.getNickname()).thenReturn("tester");

        PostCreateRequest request = new PostCreateRequest("테스트 제목", "테스트 내용");

        when(postRepository.save(any(Post.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        PostResponse response = postService.create(request, author);

        // then
        assertThat(response.title()).isEqualTo("테스트 제목");
        assertThat(response.content()).isEqualTo("테스트 내용");
        assertThat(response.authorId()).isEqualTo(1L);
        assertThat(response.authorNickname()).isEqualTo("tester");

        verify(postRepository).save(any(Post.class));
    }

    @Test
    void 게시글_목록_조회_성공() {
        // given
        User author = mock(User.class);

        when(author.getId()).thenReturn(1L);
        when(author.getNickname()).thenReturn("tester");

        Post post = Post.create(
                "테스트 제목",
                "테스트 내용",
                author
        );

        PageRequest pageable = PageRequest.of(0, 10);

        when(postRepository.findAllWithAuthor(pageable))
                .thenReturn(new PageImpl<>(List.of(post), pageable, 1));

        // when
        PostPageResponse response = postService.findAll(pageable);

        // then
        assertThat(response.content()).hasSize(1);
        assertThat(response.content().get(0).title()).isEqualTo("테스트 제목");
        assertThat(response.content().get(0).authorNickname()).isEqualTo("tester");
        assertThat(response.totalElements()).isEqualTo(1);
        assertThat(response.page()).isZero();
    }

    @Test
    void 게시글_단건_조회_성공() {
        // given
        Long postId = 5L;

        User author = mock(User.class);

        when(author.getId()).thenReturn(1L);
        when(author.getNickname()).thenReturn("tester");

        Post post = Post.create(
                "테스트 제목",
                "테스트 내용",
                author
        );

        when(postRepository.findByIdWithAuthor(postId)).thenReturn(Optional.of(post));

        // when
        PostResponse response = postService.findById(postId);

        // then
        assertThat(response.title()).isEqualTo("테스트 제목");
        assertThat(response.content()).isEqualTo("테스트 내용");
        assertThat(response.authorId()).isEqualTo(1L);
        assertThat(response.authorNickname()).isEqualTo("tester");

        verify(postRepository).findByIdWithAuthor(postId);
    }

    @Test
    void 존재하지_않는_게시글_조회_실패() {
        // given
        Long postId = 999L;

        when(postRepository.findByIdWithAuthor(postId)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> postService.findById(postId))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.POST_NOT_FOUND)
                );
    }

    @Test
    void 게시글_수정_성공() {
        // given
        Long postId = 5L;

        User author = mock(User.class);

        when(author.getId()).thenReturn(1L);
        when(author.getNickname()).thenReturn("tester");

        Post post = Post.create(
                "수정 전 제목",
                "수정 전 내용",
                author
        );

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));

        PostUpdateRequest request = new PostUpdateRequest("수정 후 제목", "수정 후 내용");

        // when
        PostResponse response = postService.update(postId, request, author);

        // then
        assertThat(response.title()).isEqualTo("수정 후 제목");
        assertThat(response.content()).isEqualTo("수정 후 내용");

        verify(postRepository).findById(postId);
    }

    @Test
    void 다른_사용자의_게시글_수정_실패() {
        // given
        Long postId = 5L;

        User author = mock(User.class);
        User otherUser = mock(User.class);

        when(author.getId()).thenReturn(1L);
        when(otherUser.getId()).thenReturn(2L);

        Post post = Post.create(
                "원래 제목",
                "원래 내용",
                author
        );

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));

        PostUpdateRequest request = new PostUpdateRequest("수정 시도", "수정 시도 내용");

        // when & then
        assertThatThrownBy(() -> postService.update(postId, request, otherUser)
        ).isInstanceOfSatisfying(BusinessException.class, exception ->
                assertThat(exception.getErrorCode())
                        .isEqualTo(ErrorCode.FORBIDDEN)
        );

        // 기존 게시글 내용이 변경되지 않았는지 확인
        assertThat(post.getTitle()).isEqualTo("원래 제목");
        assertThat(post.getContent()).isEqualTo("원래 내용");
    }

    @Test
    void 게시글_삭제_성공() {
        // given
        Long postId = 5L;

        User author = mock(User.class);
        when(author.getId()).thenReturn(1L);

        Post post = Post.create(
                "삭제할 제목",
                "삭제할 내용",
                author
        );

        when(postRepository.findById(postId)) .thenReturn(Optional.of(post));

        // when
        postService.delete(postId, author);

        // then
        verify(postRepository).delete(post);
    }

    @Test
    void 다른_사용자의_게시글_삭제_실패() {
        // given
        Long postId = 5L;

        User author = mock(User.class);
        User otherUser = mock(User.class);

        when(author.getId()).thenReturn(1L);
        when(otherUser.getId()).thenReturn(2L);

        Post post = Post.create(
                "삭제할 수 없는 제목",
                "삭제할 수 없는 내용",
                author
        );

        when(postRepository.findById(postId)).thenReturn(Optional.of(post));

        // when & then
        assertThatThrownBy(() ->
                postService.delete(postId, otherUser)
        ).isInstanceOfSatisfying(BusinessException.class, exception ->
                assertThat(exception.getErrorCode())
                        .isEqualTo(ErrorCode.FORBIDDEN)
        );

        verify(postRepository, never()).delete(any(Post.class));
    }

    @Test
    void 존재하지_않는_게시글_수정_실패() {
        // given
        Long postId = 999L;

        User author = mock(User.class);

        when(postRepository.findById(postId))
                .thenReturn(Optional.empty());

        PostUpdateRequest request =
                new PostUpdateRequest("수정할 제목", "수정할 내용");

        // when & then
        assertThatThrownBy(() -> postService.update(postId, request, author)
        ).isInstanceOfSatisfying(BusinessException.class, exception ->
                assertThat(exception.getErrorCode())
                        .isEqualTo(ErrorCode.POST_NOT_FOUND)
        );

        verify(postRepository).findById(postId);
        verify(postRepository, never()).delete(any(Post.class));
    }

    @Test
    void 존재하지_않는_게시글_삭제_실패() {
        // given
        Long postId = 999L;

        User author = mock(User.class);

        when(postRepository.findById(postId))
                .thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> postService.delete(postId, author)
        ).isInstanceOfSatisfying(BusinessException.class, exception ->
                assertThat(exception.getErrorCode())
                        .isEqualTo(ErrorCode.POST_NOT_FOUND)
        );

        verify(postRepository).findById(postId);
        verify(postRepository, never()).delete(any(Post.class));
    }
}
