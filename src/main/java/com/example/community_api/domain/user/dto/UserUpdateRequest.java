package com.example.community_api.domain.user.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(

        @Email(message = "올바른 이메일 형식이 아닙니다.")
        @Size(max = 255, message = "이메일은 255자 이하여야 합니다.")
        String email,

        @Size(min = 2, max = 30, message = "닉네임은 2자 이상 30자 이하여야 합니다.")
        String nickname

) {

    // 이메일 또는 닉네임 중 하나 이상은 전달해야 합니다.
    @AssertTrue(message = "수정할 이메일 또는 닉네임을 입력해야 합니다.")
    public boolean isAtLeastOneFieldProvided() {
        return email != null || nickname != null;
    }

    // 이메일을 전달했다면 빈 문자열은 허용하지 않습니다.
    @AssertTrue(message = "이메일은 빈 값일 수 없습니다.")
    public boolean isEmailNotBlank() {
        return email == null || !email.isBlank();
    }

    // 닉네임을 전달했다면 빈 문자열은 허용하지 않습니다.
    @AssertTrue(message = "닉네임은 빈 값일 수 없습니다.")
    public boolean isNicknameNotBlank() {
        return nickname == null || !nickname.isBlank();
    }
}