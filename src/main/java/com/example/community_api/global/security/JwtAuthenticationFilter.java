package com.example.community_api.global.security;

import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.entity.UserStatus;
import com.example.community_api.domain.user.repository.UserRepository;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Authorization 헤더 가져오기
        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        // 2. Bearer 토큰이 없으면 다음 필터로 이동
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Bearer 접두사 제거
        String token = authorizationHeader.substring(7).trim();

        // 4. JWT 유효성 검사
        if (token.isBlank() || !jwtProvider.validateToken(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 5. JWT에서 사용자 ID 추출
            Long userId = jwtProvider.getUserId(token);

            // 6. DB에서 사용자 조회
            User user = userRepository.findById(userId)
                    .orElse(null);

            // 사용자가 없거나 활성 상태가 아니면 인증하지 않음
            if (user == null || user.getStatus() != UserStatus.ACTIVE) {
                filterChain.doFilter(request, response);
                return;
            }

            // 7. 사용자 권한 생성
            var authorities = List.of(
                    new SimpleGrantedAuthority(
                            "ROLE_" + user.getRole().name()
                    )
            );

            // 8. Spring Security 인증 객체 생성
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            user,
                            null,
                            authorities
                    );

            // 9. SecurityContext에 인증 정보 등록
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (JwtException | IllegalArgumentException exception) {
            // 토큰에서 사용자 ID를 추출할 수 없는 경우 인증하지 않음
        }

        // 10. 다음 필터로 이동
        filterChain.doFilter(request, response);
    }
}
