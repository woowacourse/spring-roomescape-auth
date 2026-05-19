package roomescape.user.application.exception;

import org.springframework.http.HttpStatus;
import roomescape.global.ErrorCode;

public enum LoginErrorCode implements ErrorCode {
    DUPLICATE_USERNAME(HttpStatus.CONFLICT, "이미 존재하는 username입니다"),;

    private final HttpStatus status;
    private final String message;

    LoginErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    @Override
    public HttpStatus status() {
        return status;
    }

    @Override
    public String message() {
        return message;
    }
}
