package com.example.community_api.domain.user.service;

import com.example.community_api.domain.user.dto.UserResponse;
import com.example.community_api.domain.user.dto.UserUpdateRequest;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.domain.user.entity.UserStatus;
import com.example.community_api.domain.user.repository.UserRepository;
import com.example.community_api.global.exception.BusinessException;
import com.example.community_api.global.exception.ErrorCode;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void 회원_탈퇴_성공() {
        // given
        Long userId = 1L;

        User user = User.create(
                "tester@example.com",
                "encodedPassword",
                "tester"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // when
        userService.withdraw(userId);

        // then
        assertThat(user.getStatus()).isEqualTo(UserStatus.WITHDRAWN);

        verify(userRepository).findById(userId);
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void 정지된_회원_탈퇴_실패() {
        // given
        Long userId = 1L;

        User user = User.create(
                "tester@example.com",
                "encodedPassword",
                "tester"
        );

        user.suspend();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // when & then
        assertThatThrownBy(() -> userService.withdraw(userId))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.DATA_CONFLICT)
                );

        assertThat(user.getStatus()).isEqualTo(UserStatus.SUSPENDED);

        verify(userRepository).findById(userId);
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void 이미_탈퇴한_회원_탈퇴_실패() {
        // given
        Long userId = 1L;

        User user = User.create(
                "tester@example.com",
                "encodedPassword",
                "tester"
        );

        user.withdraw();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // when & then
        assertThatThrownBy(() -> userService.withdraw(userId))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.DATA_CONFLICT)
                );

        assertThat(user.getStatus()).isEqualTo(UserStatus.WITHDRAWN);

        verify(userRepository).findById(userId);
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void 존재하지_않는_회원_탈퇴_실패() {
        // given
        Long userId = 999L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.withdraw(userId))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.USER_NOT_FOUND)
                );

        verify(userRepository).findById(userId);
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void 회원_닉네임_수정_성공() {
        // given
        Long userId = 1L;

        User user = User.create(
                "tester@example.com",
                "encodedPassword",
                "tester"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        when(userRepository.existsByNicknameAndIdNot("newTester", userId))
                .thenReturn(false);

        UserUpdateRequest request = new UserUpdateRequest(null, "newTester");

        // when
        UserResponse response = userService.updateProfile(userId, request);

        // then
        assertThat(response.nickname()).isEqualTo("newTester");
        assertThat(user.getNickname()).isEqualTo("newTester");

        verify(userRepository).existsByNicknameAndIdNot("newTester", userId);
    }

    @Test
    void 중복_닉네임_수정_실패() {
        // given
        Long userId = 1L;

        User user = User.create(
                "tester@example.com",
                "encodedPassword",
                "tester"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        when(userRepository.existsByNicknameAndIdNot("test2", userId))
                .thenReturn(true);

        UserUpdateRequest request = new UserUpdateRequest(null, "test2");

        // when & then
        assertThatThrownBy(() -> userService.updateProfile(userId, request))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.DUPLICATE_NICKNAME)
                );

        assertThat(user.getNickname()).isEqualTo("tester");
    }

    @Test
    void 회원_정지_성공() {
        // given
        Long userId = 1L;

        User user = User.create(
                "tester@example.com",
                "encodedPassword",
                "tester"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // when
        UserResponse response = userService.suspend(userId);

        // then
        assertThat(response.status()).isEqualTo(UserStatus.SUSPENDED);
        assertThat(user.getStatus()).isEqualTo(UserStatus.SUSPENDED);
    }

    @Test
    void 회원_활성화_성공() {
        // given
        Long userId = 1L;

        User user = User.create(
                "tester@example.com",
                "encodedPassword",
                "tester"
        );

        user.suspend();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // when
        UserResponse response = userService.activate(userId);

        // then
        assertThat(response.status()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }
}
