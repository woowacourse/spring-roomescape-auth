package roomescape.domain.exception;

public class ForbiddenException extends DomainException {

    public ForbiddenException() {
        super(DomainReason.ACCESS_DENIED);
    }
}
