package com.example.community_api.global.exception;

import com.example.community_api.domain.auth.controller.AuthController;
import com.example.community_api.domain.auth.dto.LoginRequest;
import com.example.community_api.domain.auth.service.AuthService;
import com.example.community_api.domain.comment.controller.CommentController;
import com.example.community_api.domain.comment.dto.CommentCreateRequest;
import com.example.community_api.domain.comment.service.CommentService;
import com.example.community_api.domain.post.controller.PostController;
import com.example.community_api.domain.post.service.PostService;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.repository.UserRepository;
import com.example.community_api.global.config.SecurityConfig;
import com.example.community_api.global.security.JwtAuthenticationFilter;
import com.example.community_api.global.security.JwtProvider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        AuthController.class,
        PostController.class,
        CommentController.class
})
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        GlobalExceptionHandler.class
})
class ValidationExceptionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private PostService postService;

    @MockitoBean
    private CommentService commentService;

    @MockitoBean
    private JwtProvider jwtProvider;

    @MockitoBean
    private UserRepository userRepository;

    private static final String TOKEN = "valid-token";

    @BeforeEach
    void setUp() {
        when(jwtProvider.validateToken(TOKEN)).thenReturn(true);
        when(jwtProvider.getUserId(TOKEN)).thenReturn(1L);

        User user = User.create(
                "tester@example.com",
                "encoded-password",
                "tester"
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    }

    @Test
    void 회원가입_잘못된_이메일_형식은_400을_반환한다() throws Exception {
        String requestBody = """
                {
                    "email": "invalid-email",
                    "password": "Password123!",
                    "nickname": "tester"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.message")
                        .value("요청 값이 올바르지 않습니다."))
                .andExpect(jsonPath("$.errors.email")
                        .value("올바른 이메일 형식이 아닙니다."))
                .andExpect(jsonPath("$.timestamp").exists());

        verifyNoInteractions(authService);
    }

    @Test
    void 회원가입_필수값이_누락되면_400을_반환한다() throws Exception {
        String requestBody = """
                {
                    "password": "Password123!",
                    "nickname": "tester"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.errors.email")
                        .value("이메일은 필수 입력값입니다."));

        verifyNoInteractions(authService);
    }

    @Test
    void 게시글_제목이_누락되면_400을_반환한다() throws Exception {
        String requestBody = """
                {
                    "content": "게시글 내용입니다."
                }
                """;

        mockMvc.perform(post("/api/v1/posts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.errors.title")
                        .value("게시글 제목은 필수 입력값입니다."));

        verifyNoInteractions(postService);
    }

    @Test
    void 게시글_내용이_누락되면_400을_반환한다() throws Exception {
        String requestBody = """
                {
                    "title": "테스트 게시글"
                }
                """;

        mockMvc.perform(post("/api/v1/posts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.errors.content")
                        .value("게시글 내용은 필수 입력값입니다."));

        verifyNoInteractions(postService);
    }

    @Test
    void loginWithInvalidCredentialsReturnsUnauthorized() throws Exception {

        org.mockito.Mockito.doThrow(
                new BusinessException(ErrorCode.AUTHENTICATION_FAILED)
        ).when(authService).login(
                org.mockito.ArgumentMatchers.any(LoginRequest.class)
        );

        mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "email": "test@example.com",
                                        "password": "WrongPassword123!"
                                    }
                                    """)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_FAILED"))
                .andExpect(jsonPath("$.message")
                        .value("이메일 또는 비밀번호가 올바르지 않습니다."));
    }

    @Test
    void 존재하지_않는_게시글에_댓글을_작성하면_404를_반환한다() throws Exception {

        doThrow(new BusinessException(ErrorCode.POST_NOT_FOUND))
                .when(commentService)
                .create(
                        eq(999L),
                        any(CommentCreateRequest.class),
                        any(User.class)
                );

        String requestBody = """
            {
                "content": "존재하지 않는 게시글에 작성하는 댓글입니다."
            }
            """;

        mockMvc.perform(post("/api/v1/posts/999/comments")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("POST_NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("게시글을 찾을 수 없습니다."))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(commentService).create(
                eq(999L),
                any(CommentCreateRequest.class),
                any(User.class)
        );
    }

    @Test
    void 다른_사용자의_댓글을_삭제하면_403을_반환한다() throws Exception {

        doThrow(new BusinessException(ErrorCode.FORBIDDEN))
                .when(commentService)
                .delete(
                        eq(100L),
                        any(User.class)
                );

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .delete("/api/v1/comments/100")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(jsonPath("$.message")
                        .value("해당 작업을 수행할 권한이 없습니다."))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(commentService).delete(
                eq(100L),
                any(User.class)
        );
    }
}
