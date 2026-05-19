package roomescape.domain;

import java.util.Objects;

public class Password {
    public static final String PASSWORD_SHOULD_NOT_BE_NULL = "비밀번호가 입력되어야 합니다.";
    private static final String INVALID_PASSWORD_LENGTH = "비밀번호는 4자 이상이어야 합니다.";
    private static final int MIN_LENGTH = 4;

    private final String value;

    private Password(String value) {
        this.value = value;
    }

    public static Password from(String value) {
        if (value == null) {
            throw new IllegalArgumentException(PASSWORD_SHOULD_NOT_BE_NULL);
        }
        if (value.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(INVALID_PASSWORD_LENGTH);
        }
        return new Password(value);
    }

    public boolean matches(String raw) {
        return Objects.equals(value, raw);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Password password = (Password) o;
        return Objects.equals(value, password.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
