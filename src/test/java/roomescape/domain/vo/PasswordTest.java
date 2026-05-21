package roomescape.domain.vo;

import org.junit.jupiter.api.Test;
import roomescape.domain.exception.InvalidValueException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordTest {

    @Test
    void 유효한_비밀번호는_예외가_발생하지_않는다() {
        assertThatCode(() -> new Password("Password1!"))
                .doesNotThrowAnyException();
    }

    @Test
    void 공백이면_예외() {
        assertThatThrownBy(() -> new Password(""))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void null이면_예외() {
        assertThatThrownBy(() -> new Password(null))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void 공백_문자_포함이면_예외() {
        assertThatThrownBy(() -> new Password("Pass word1!"))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void 소문자_없으면_예외() {
        assertThatThrownBy(() -> new Password("PASSWORD1!"))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void 대문자_없으면_예외() {
        assertThatThrownBy(() -> new Password("password1!"))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void 숫자_없으면_예외() {
        assertThatThrownBy(() -> new Password("Password!"))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void 특수문자_없으면_예외() {
        assertThatThrownBy(() -> new Password("Password1"))
                .isInstanceOf(InvalidValueException.class);
    }
}
