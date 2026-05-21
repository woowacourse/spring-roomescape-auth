package roomescape.common.exception.code;

import org.springframework.http.HttpStatus;

public enum StoreErrorCode implements ErrorCode {
    NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 매장입니다."),
    MANAGER_NOT_FOUND(HttpStatus.BAD_REQUEST, "존재하지 않는 매니저입니다."),
    REFERENCED_BY_RESERVATION(HttpStatus.CONFLICT, "예약이 존재하여 매장을 삭제할 수 없습니다.");

    private final HttpStatus httpStatus;
    private final String message;

    StoreErrorCode(HttpStatus httpStatus, String message) {
        this.httpStatus = httpStatus;
        this.message = message;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
