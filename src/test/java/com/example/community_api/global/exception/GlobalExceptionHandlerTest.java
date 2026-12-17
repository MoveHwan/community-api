package com.example.community_api.global.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void BusinessException_처리_성공() {
        BusinessException exception = new BusinessException(ErrorCode.DUPLICATE_EMAIL);

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleBusinessException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(409);
        assertThat(response.getBody().code()).isEqualTo("DUPLICATE_EMAIL");
        assertThat(response.getBody().message()).isEqualTo("이미 사용 중인 이메일입니다.");
        assertThat(response.getBody().errors()).isEmpty();
        assertThat(response.getBody().timestamp()).isNotNull();
    }

    @Test
    void Validation_예외_처리_성공() {
        BindingResult bindingResult = mock(BindingResult.class);

        FieldError emailError = new FieldError(
                "signupRequest",
                "email",
                "올바른 이메일 형식이어야 합니다."
        );

        FieldError nicknameError = new FieldError(
                "signupRequest",
                "nickname",
                "닉네임은 필수입니다."
        );

        when(bindingResult.getFieldErrors()).thenReturn(List.of(emailError, nicknameError));

        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ErrorResponse> response =
                exceptionHandler.handleValidationException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(400);
        assertThat(response.getBody().code()).isEqualTo("INVALID_INPUT");
        assertThat(response.getBody().message())
                .isEqualTo("요청 값이 올바르지 않습니다.");

        assertThat(response.getBody().errors())
                .containsEntry("email", "올바른 이메일 형식이어야 합니다.")
                .containsEntry("nickname", "닉네임은 필수입니다.");

        assertThat(response.getBody().timestamp()).isNotNull();
    }

    @Test
    void DataIntegrityViolationException_처리_성공() {
        DataIntegrityViolationException exception =
                new DataIntegrityViolationException("중복 데이터");

        ResponseEntity<ErrorResponse> response =
                exceptionHandler.handleDataIntegrityViolation(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(409);
        assertThat(response.getBody().code()).isEqualTo("DATA_CONFLICT");
        assertThat(response.getBody().message())
                .isEqualTo("요청한 데이터가 기존 데이터와 충돌합니다.");
        assertThat(response.getBody().errors()).isEmpty();
        assertThat(response.getBody().timestamp()).isNotNull();
    }

    @Test
    void 일반_Exception_처리_성공() {
        Exception exception = new RuntimeException("예상하지 못한 오류");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(500);
        assertThat(response.getBody().code()).isEqualTo("INTERNAL_SERVER_ERROR");
        assertThat(response.getBody().message()).isEqualTo("서버 내부 오류가 발생했습니다.");
        assertThat(response.getBody().errors()).isEmpty();
        assertThat(response.getBody().timestamp()).isNotNull();
    }

    @Test
    void ErrorResponse_에러코드만으로_생성_성공() {
        ErrorResponse response = ErrorResponse.of(ErrorCode.POST_NOT_FOUND);

        assertThat(response.status()).isEqualTo(404);
        assertThat(response.code()).isEqualTo("POST_NOT_FOUND");
        assertThat(response.message()).isEqualTo("게시글을 찾을 수 없습니다.");
        assertThat(response.errors()).isEmpty();
        assertThat(response.timestamp()).isNotNull();
    }

    @Test
    void ErrorResponse_에러코드와_상세오류로_생성_성공() {
        Map<String, String> errors = Map.of(
                "email", "이메일 형식이 올바르지 않습니다."
        );

        ErrorResponse response = ErrorResponse.of(ErrorCode.INVALID_INPUT, errors);

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.code()).isEqualTo("INVALID_INPUT");
        assertThat(response.errors()).containsEntry("email", "이메일 형식이 올바르지 않습니다.");
        assertThat(response.timestamp()).isNotNull();
    }
}
