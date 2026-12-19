package com.example.community_api.global.config;

import com.example.community_api.domain.auth.controller.AuthController;
import com.example.community_api.domain.auth.service.AuthService;
import com.example.community_api.domain.comment.controller.CommentController;
import com.example.community_api.domain.comment.service.CommentService;
import com.example.community_api.domain.post.controller.PostController;
import com.example.community_api.domain.post.service.PostService;
import com.example.community_api.domain.user.repository.UserRepository;
import com.example.community_api.global.security.JwtAuthenticationFilter;
import com.example.community_api.global.security.JwtProvider;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        PostController.class,
        AuthController.class,
        CommentController.class
})
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class
})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PostService postService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private CommentService commentService;

    @MockitoBean
    private JwtProvider jwtProvider;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void 회원가입은_인증없이_접근할_수_있다() throws Exception {
        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 로그인은_인증없이_접근할_수_있다() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 게시글_목록_조회는_인증없이_접근할_수_있다() throws Exception {
        mockMvc.perform(get("/api/v1/posts"))
                .andExpect(status().isOk());
    }

    @Test
    void 게시글_단건_조회는_인증없이_접근할_수_있다() throws Exception {
        mockMvc.perform(get("/api/v1/posts/1"))
                .andExpect(status().isOk());
    }

    @Test
    void 게시글_작성은_인증이_필요하다() throws Exception {
        mockMvc.perform(post("/api/v1/posts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 게시글_수정은_인증이_필요하다() throws Exception {
        mockMvc.perform(put("/api/v1/posts/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 게시글_삭제는_인증이_필요하다() throws Exception {
        mockMvc.perform(delete("/api/v1/posts/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 댓글_목록_조회는_인증없이_접근할_수_있다() throws Exception {
        mockMvc.perform(get("/api/v1/posts/1/comments"))
                .andExpect(status().isOk());
    }

    @Test
    void 댓글_작성은_인증이_필요하다() throws Exception {
        mockMvc.perform(post("/api/v1/posts/1/comments"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 댓글_수정은_인증이_필요하다() throws Exception {
        mockMvc.perform(put("/api/v1/comments/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 댓글_삭제는_인증이_필요하다() throws Exception {
        mockMvc.perform(delete("/api/v1/comments/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 세션을_생성하지_않는다() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/posts"))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) result.getRequest().getSession(false);

        assertThat(session).isNull();
    }
}
