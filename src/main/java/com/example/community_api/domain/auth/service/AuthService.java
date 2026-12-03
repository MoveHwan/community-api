package com.example.community_api.domain.auth.service;

import com.example.community_api.domain.auth.dto.SignupRequest;
import com.example.community_api.domain.user.dto.UserResponse;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.repository.UserRepository;
import com.example.community_api.global.exception.BusinessException;
import com.example.community_api.global.exception.ErrorCode;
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
}