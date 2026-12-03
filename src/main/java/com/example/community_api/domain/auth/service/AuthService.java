package com.example.community_api.domain.auth.service;

import com.example.community_api.domain.auth.dto.SignupRequest;
import com.example.community_api.domain.user.dto.UserResponse;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "닉네임은 2자 이상이어야 합니다."
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이미 사용 중인 이메일입니다."
            );
        }

        if (userRepository.existsByNickname(nickname)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이미 사용 중인 닉네임입니다."
            );
        }

        String encodedPassword = passwordEncoder.encode(
                request.password()
        );

        User user = User.create(
                email,
                encodedPassword,
                nickname
        );

        User savedUser = userRepository.save(user);

        return UserResponse.from(savedUser);
    }
}