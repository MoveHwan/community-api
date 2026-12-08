package com.example.community_api.domain.auth.service;

import com.example.community_api.domain.auth.dto.LoginRequest;
import com.example.community_api.domain.auth.dto.LoginResponse;
import com.example.community_api.domain.auth.dto.SignupRequest;
import com.example.community_api.domain.user.dto.UserResponse;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.entity.UserStatus;
import com.example.community_api.domain.user.repository.UserRepository;
import com.example.community_api.global.config.JwtProperties;
import com.example.community_api.global.exception.BusinessException;
import com.example.community_api.global.exception.ErrorCode;
import com.example.community_api.global.security.JwtProvider;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final JwtProperties jwtProperties;

    @Transactional
    public UserResponse signup(SignupRequest request) {

        String email = request.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        String nickname = request.nickname()
                .strip();

        if (nickname.length() < 2) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }

        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        if (userRepository.existsByNickname(nickname)) {
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
        }

        String encodedPassword = passwordEncoder.encode(request.password());

        User user = User.create(
                email,
                encodedPassword,
                nickname
        );

        User savedUser = userRepository.save(user);

        return UserResponse.from(savedUser);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        String email = request.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BusinessException(ErrorCode.AUTHENTICATION_FAILED)
                );

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.AUTHENTICATION_FAILED);
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(ErrorCode.AUTHENTICATION_FAILED);
        }

        String accessToken = jwtProvider.createAccessToken(user.getId());

        return new LoginResponse(
                accessToken,
                "Bearer",
                jwtProperties.getAccessTokenExpiration() / 1000
        );
    }
}
