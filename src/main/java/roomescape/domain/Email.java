package roomescape.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public class Email {
    public static final String EMAIL_SHOULD_NOT_BE_NULL = "이메일이 입력되어야 합니다.";
    private static final String INVALID_EMAIL_FORMAT = "이메일 형식이 올바르지 않습니다.";
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final String value;

    private Email(String value) {
        this.value = value;
    }

    public static Email from(String value) {
        if (value == null) {
            throw new IllegalArgumentException(EMAIL_SHOULD_NOT_BE_NULL);
        }
        String stripped = value.strip();
        if (!EMAIL_PATTERN.matcher(stripped).matches()) {
            throw new IllegalArgumentException(INVALID_EMAIL_FORMAT);
        }
        return new Email(stripped);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Email email = (Email) o;
        return Objects.equals(value, email.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
