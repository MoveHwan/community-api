package com.example.community_api.domain.user.controller;

import com.example.community_api.domain.user.dto.UserResponse;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.entity.UserRole;
import com.example.community_api.domain.user.entity.UserStatus;
import com.example.community_api.domain.user.service.UserService;
import com.example.community_api.domain.user.repository.UserRepository;
import com.example.community_api.global.config.SecurityConfig;
import com.example.community_api.global.security.JwtAuthenticationFilter;
import com.example.community_api.global.security.JwtProvider;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class
})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtProvider jwtProvider;

    @MockitoBean
    private UserRepository userRepository;

    private User createUser(UserRole role) {
        User user = User.create(
                "tester@example.com",
                "encodedPassword",
                "tester"
        );

        ReflectionTestUtils.setField(user, "id", 1L);
        ReflectionTestUtils.setField(user, "role", role);

        return user;
    }

    private RequestPostProcessor authenticatedAs(User user) {
        String authority = "ROLE_" + user.getRole().name();

        return authentication(
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        List.of(new SimpleGrantedAuthority(authority))
                )
        );
    }

    private UserResponse createUserResponse() {
        return new UserResponse(
                1L,
                "tester@example.com",
                "tester",
                UserRole.USER,
                UserStatus.ACTIVE,
                Instant.now()
        );
    }

    @Test
    void 내_정보_조회_성공() throws Exception {
        User user = createUser(UserRole.USER);

        mockMvc.perform(get("/api/v1/users/me")
                        .with(authenticatedAs(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("tester@example.com"))
                .andExpect(jsonPath("$.nickname").value("tester"));
    }

    @Test
    void 내_정보_조회는_인증이_필요하다() throws Exception {
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 내_정보_수정_성공() throws Exception {
        User user = createUser(UserRole.USER);

        when(userService.updateProfile(eq(1L), any()))
                .thenReturn(createUserResponse());

        mockMvc.perform(patch("/api/v1/users/me")
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nickname": "tester"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("tester"));

        verify(userService).updateProfile(eq(1L), any());
    }

    @Test
    void 내_정보_수정은_잘못된_이메일이면_실패한다() throws Exception {
        User user = createUser(UserRole.USER);

        mockMvc.perform(patch("/api/v1/users/me")
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "invalid-email"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(userService, never()).updateProfile(anyLong(), any());
    }

    @Test
    void 회원_탈퇴_성공() throws Exception {
        User user = createUser(UserRole.USER);

        mockMvc.perform(delete("/api/v1/users/me")
                        .with(authenticatedAs(user)))
                .andExpect(status().isNoContent());

        verify(userService).withdraw(1L);
    }

    @Test
    void 회원_탈퇴는_인증이_필요하다() throws Exception {
        mockMvc.perform(delete("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());

        verify(userService, never()).withdraw(anyLong());
    }

    @Test
    void 전체_회원_조회는_ADMIN만_가능하다() throws Exception {
        User admin = createUser(UserRole.ADMIN);

        when(userService.findAll()).thenReturn(List.of(createUserResponse()));

        mockMvc.perform(get("/api/v1/users/admin")
                        .with(authenticatedAs(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("tester@example.com"));

        verify(userService).findAll();
    }

    @Test
    void 전체_회원_조회는_USER이면_접근할_수_없다() throws Exception {
        User user = createUser(UserRole.USER);

        mockMvc.perform(get("/api/v1/users/admin")
                        .with(authenticatedAs(user)))
                .andExpect(status().isForbidden());

        verify(userService, never()).findAll();
    }

    @Test
    void 회원_정지는_ADMIN만_가능하다() throws Exception {
        User admin = createUser(UserRole.ADMIN);

        when(userService.suspend(2L)).thenReturn(createUserResponse());

        mockMvc.perform(patch("/api/v1/users/2/suspend")
                        .with(authenticatedAs(admin)))
                .andExpect(status().isOk());

        verify(userService).suspend(2L);
    }

    @Test
    void 회원_정지는_USER이면_할_수_없다() throws Exception {
        User user = createUser(UserRole.USER);

        mockMvc.perform(patch("/api/v1/users/2/suspend")
                        .with(authenticatedAs(user)))
                .andExpect(status().isForbidden());

        verify(userService, never()).suspend(anyLong());
    }

    @Test
    void 회원_활성화는_ADMIN만_가능하다() throws Exception {
        User admin = createUser(UserRole.ADMIN);

        when(userService.activate(2L)).thenReturn(createUserResponse());

        mockMvc.perform(patch("/api/v1/users/2/activate")
                        .with(authenticatedAs(admin)))
                .andExpect(status().isOk());

        verify(userService).activate(2L);
    }

    @Test
    void 회원_활성화는_USER이면_할_수_없다() throws Exception {
        User user = createUser(UserRole.USER);

        mockMvc.perform(patch("/api/v1/users/2/activate")
                        .with(authenticatedAs(user)))
                .andExpect(status().isForbidden());

        verify(userService, never()).activate(anyLong());
    }
}
