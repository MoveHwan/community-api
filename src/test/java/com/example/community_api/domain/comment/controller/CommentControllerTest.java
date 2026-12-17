package com.example.community_api.domain.comment.controller;

import com.example.community_api.domain.comment.dto.CommentCreateRequest;
import com.example.community_api.domain.comment.dto.CommentPageResponse;
import com.example.community_api.domain.comment.dto.CommentResponse;
import com.example.community_api.domain.comment.dto.CommentUpdateRequest;
import com.example.community_api.domain.comment.service.CommentService;
import com.example.community_api.domain.user.entity.User;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CommentControllerTest {

    private MockMvc mockMvc;

    private CommentService commentService;

    private User user;

    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        commentService = mock(CommentService.class);
        user = mock(User.class);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        CommentController commentController = new CommentController(commentService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(commentController)
                .setValidator(validator)
                .setCustomArgumentResolvers(
                        new PageableHandlerMethodArgumentResolver(),
                        new AuthenticationPrincipalArgumentResolver()
                )
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        List.of()
                )
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();

        if (validator != null) {
            validator.close();
        }
    }

    @Test
    void 댓글_작성_성공() throws Exception {
        CommentResponse response = new CommentResponse(
                1L,
                "테스트 댓글",
                5L,
                10L,
                "tester",
                Instant.now(),
                Instant.now()
        );

        when(commentService.create(
                eq(5L),
                any(CommentCreateRequest.class),
                eq(user)
        )).thenReturn(response);

        mockMvc.perform(post("/api/v1/posts/5/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "content": "테스트 댓글"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.content").value("테스트 댓글"))
                .andExpect(jsonPath("$.postId").value(5))
                .andExpect(jsonPath("$.authorId").value(10))
                .andExpect(jsonPath("$.authorNickname").value("tester"));

        verify(commentService).create(
                eq(5L),
                any(CommentCreateRequest.class),
                eq(user)
        );
    }

    @Test
    void 댓글_작성_실패_내용이_비어있음() throws Exception {
        mockMvc.perform(post("/api/v1/posts/5/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "content": ""
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(commentService, never()).create(
                anyLong(),
                any(CommentCreateRequest.class),
                any(User.class)
        );
    }

    @Test
    void 댓글_목록_조회_성공() throws Exception {
        CommentResponse comment = new CommentResponse(
                1L,
                "테스트 댓글",
                5L,
                10L,
                "tester",
                Instant.now(),
                Instant.now()
        );

        CommentPageResponse response = new CommentPageResponse(
                List.of(comment),
                0,
                10,
                1,
                1,
                true,
                true
        );

        when(commentService.findAll(eq(5L), any(Pageable.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/posts/5/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].content").value("테스트 댓글"))
                .andExpect(jsonPath("$.content[0].postId").value(5))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(commentService).findAll(
                eq(5L),
                eq(PageRequest.of(0, 10))
        );
    }

    @Test
    void 댓글_목록_조회_페이지_요청_성공() throws Exception {
        CommentPageResponse response = new CommentPageResponse(
                List.of(),
                1,
                5,
                0,
                0,
                false,
                true
        );

        when(commentService.findAll(eq(5L), any(Pageable.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/posts/5/comments")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5));

        verify(commentService).findAll(
                eq(5L),
                eq(PageRequest.of(1, 5))
        );
    }

    @Test
    void 댓글_수정_성공() throws Exception {
        CommentResponse response = new CommentResponse(
                1L,
                "수정된 댓글",
                5L,
                10L,
                "tester",
                Instant.now(),
                Instant.now()
        );

        when(commentService.update(
                eq(1L),
                any(CommentUpdateRequest.class),
                eq(user)
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "content": "수정된 댓글"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.content").value("수정된 댓글"))
                .andExpect(jsonPath("$.postId").value(5))
                .andExpect(jsonPath("$.authorNickname").value("tester"));

        verify(commentService).update(
                eq(1L),
                any(CommentUpdateRequest.class),
                eq(user)
        );
    }

    @Test
    void 댓글_삭제_성공() throws Exception {
        doNothing().when(commentService).delete(1L, user);

        mockMvc.perform(delete("/api/v1/comments/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(commentService).delete(1L, user);
    }
}
