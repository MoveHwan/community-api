package com.example.community_api.domain.user.service;

import com.example.community_api.domain.user.dto.UserResponse;
import com.example.community_api.domain.user.dto.UserUpdateRequest;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.entity.UserStatus;
import com.example.community_api.domain.user.repository.UserRepository;
import com.example.community_api.global.exception.BusinessException;
import com.example.community_api.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    // 전체 회원 목록 조회
    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    // 내 정보 수정
    @Transactional
    public UserResponse updateProfile(Long userId, UserUpdateRequest request) {
        User user = findUserById(userId);

        // 이메일 변경 요청이 있는 경우
        if (request.email() != null) {
            if (userRepository.existsByEmailAndIdNot(request.email(), userId)) {
                throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
            }

            user.changeEmail(request.email());
        }

        // 닉네임 변경 요청이 있는 경우
        if (request.nickname() != null) {
            if (userRepository.existsByNicknameAndIdNot(request.nickname(), userId)) {
                throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
            }

            user.changeNickname(request.nickname());
        }

        return UserResponse.from(user);
    }

    // 회원 정지
    @Transactional
    public UserResponse suspend(Long userId) {
        User user = findUserById(userId);

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.DATA_CONFLICT);
        }

        user.suspend();

        return UserResponse.from(user);
    }

    // 회원 활성화
    @Transactional
    public UserResponse activate(Long userId) {
        User user = findUserById(userId);

        if (user.getStatus() != UserStatus.SUSPENDED) {
            throw new BusinessException(ErrorCode.DATA_CONFLICT);
        }

        user.activate();

        return UserResponse.from(user);
    }

    // 회원 탈퇴
    @Transactional
    public void withdraw(Long userId) {
        User user = findUserById(userId);

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.DATA_CONFLICT);
        }

        user.withdraw();
    }

    // 회원 조회
    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new BusinessException(ErrorCode.USER_NOT_FOUND)
                );
    }
}