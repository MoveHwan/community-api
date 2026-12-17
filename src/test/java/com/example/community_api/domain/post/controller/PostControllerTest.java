package com.example.community_api.domain.post.controller;

import com.example.community_api.domain.post.dto.PostCreateRequest;
import com.example.community_api.domain.post.dto.PostPageResponse;
import com.example.community_api.domain.post.dto.PostResponse;
import com.example.community_api.domain.post.dto.PostUpdateRequest;
import com.example.community_api.domain.post.service.PostService;
import com.example.community_api.domain.user.entity.User;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.support.ConfigurableWebBindingInitializer;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PostControllerTest {

    private MockMvc mockMvc;

    private PostService postService;

    private User user;

    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        postService = mock(PostService.class);
        user = mock(User.class);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        PostController postController = new PostController(postService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(postController)
                .setValidator(validator)
                .setCustomArgumentResolvers(
                        new PageableHandlerMethodArgumentResolver(),
                        new org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver()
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
    void 게시글_작성_성공() throws Exception {
        PostCreateRequest request = new PostCreateRequest("테스트 제목", "테스트 내용");

        PostResponse response = new PostResponse(
                1L,
                "테스트 제목",
                "테스트 내용",
                10L,
                "tester",
                Instant.now(),
                Instant.now()
        );

        when(postService.create(any(PostCreateRequest.class), eq(user)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "테스트 제목",
                                    "content": "테스트 내용"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("테스트 제목"))
                .andExpect(jsonPath("$.content").value("테스트 내용"))
                .andExpect(jsonPath("$.authorId").value(10))
                .andExpect(jsonPath("$.authorNickname").value("tester"));

        verify(postService).create(any(PostCreateRequest.class), eq(user));
    }

    @Test
    void 게시글_작성_실패_제목이_비어있음() throws Exception {
        mockMvc.perform(post("/api/v1/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "content": "테스트 내용"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(postService, never()).create(any(PostCreateRequest.class), any(User.class));
    }

    @Test
    void 게시글_목록_조회_성공() throws Exception {
        PostResponse post = new PostResponse(
                1L,
                "테스트 제목",
                "테스트 내용",
                10L,
                "tester",
                Instant.now(),
                Instant.now()
        );

        PostPageResponse response = new PostPageResponse(
                List.of(post),
                0,
                10,
                1,
                1,
                true,
                true
        );

        when(postService.findAll(any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("테스트 제목"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(postService).findAll(PageRequest.of(0, 10));
    }

    @Test
    void 게시글_목록_조회_페이지_요청_성공() throws Exception {
        PostPageResponse response = new PostPageResponse(
                List.of(),
                1,
                5,
                0,
                0,
                false,
                true
        );

        when(postService.findAll(any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/posts")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5));

        verify(postService).findAll(PageRequest.of(1, 5));
    }

    @Test
    void 게시글_단건_조회_성공() throws Exception {
        PostResponse response = new PostResponse(
                5L,
                "테스트 제목",
                "테스트 내용",
                10L,
                "tester",
                Instant.now(),
                Instant.now()
        );

        when(postService.findById(5L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/posts/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("테스트 제목"))
                .andExpect(jsonPath("$.authorNickname").value("tester"));

        verify(postService).findById(5L);
    }

    @Test
    void 게시글_수정_성공() throws Exception {
        PostResponse response = new PostResponse(
                5L,
                "수정된 제목",
                "수정된 내용",
                10L,
                "tester",
                Instant.now(),
                Instant.now()
        );

        when(postService.update(
                eq(5L),
                any(PostUpdateRequest.class),
                eq(user)
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/posts/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "수정된 제목",
                                    "content": "수정된 내용"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("수정된 제목"))
                .andExpect(jsonPath("$.content").value("수정된 내용"));

        verify(postService).update(
                eq(5L),
                any(PostUpdateRequest.class),
                eq(user)
        );
    }

    @Test
    void 게시글_수정_실패_제목이_비어있음() throws Exception {
        mockMvc.perform(put("/api/v1/posts/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "content": "수정된 내용"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(postService, never())
                .update(
                        anyLong(),
                        any(PostUpdateRequest.class),
                        any(User.class)
                );
    }

    @Test
    void 게시글_삭제_성공() throws Exception {
        doNothing().when(postService).delete(5L, user);

        mockMvc.perform(delete("/api/v1/posts/5"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(postService).delete(5L, user);
    }
}
