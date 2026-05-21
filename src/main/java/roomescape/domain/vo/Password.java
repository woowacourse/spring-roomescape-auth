package roomescape.domain.vo;

import roomescape.domain.exception.DomainReason;
import roomescape.domain.exception.InvalidValueException;

import java.util.regex.Pattern;

public record Password(
        String value
) {
    private static final String FIELD_NAME = "비밀번호";

    private static final Pattern HAS_LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern HAS_UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("\\d");
    private static final Pattern HAS_SPECIAL = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");
    private static final Pattern HAS_WHITESPACE = Pattern.compile("\\s");

    public Password {
        validate(value);
    }

    private static void validate(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException(DomainReason.VALUE_BLANK, FIELD_NAME);
        }
        if (HAS_WHITESPACE.matcher(value).find()) {
            throw new InvalidValueException(DomainReason.PASSWORD_CONTAINS_WHITESPACE);
        }

        if (!HAS_LOWERCASE.matcher(value).find()) {
            throw new InvalidValueException(DomainReason.PASSWORD_MISSING_LOWERCASE);
        }
        if (!HAS_UPPERCASE.matcher(value).find()) {
            throw new InvalidValueException(DomainReason.PASSWORD_MISSING_UPPERCASE);
        }
        if (!HAS_DIGIT.matcher(value).find()) {
            throw new InvalidValueException(DomainReason.PASSWORD_MISSING_DIGIT);
        }
        if (!HAS_SPECIAL.matcher(value).find()) {
            throw new InvalidValueException(DomainReason.PASSWORD_MISSING_SPECIAL);
        }
    }

    @Override
    public String toString() {
        return "Password[****]";
    }
}
