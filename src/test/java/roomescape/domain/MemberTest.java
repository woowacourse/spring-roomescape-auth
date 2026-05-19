package roomescape.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import roomescape.domain.exception.DomainValidationException;

class MemberTest {

    @Test
    @DisplayName("유효한 값으로 회원을 생성한다")
    void create() {
        assertDoesNotThrow(() -> new Member(1L, "카프카", "kafka@roomescape.com", "password"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    @DisplayName("이름이 비어 있으면 예외가 발생한다")
    void create_blankName(String name) {
        assertThatThrownBy(() -> new Member(1L, name, "kafka@roomescape.com", "password"))
                .isInstanceOf(DomainValidationException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    @DisplayName("이메일이 비어 있으면 예외가 발생한다")
    void create_blankEmail(String email) {
        assertThatThrownBy(() -> new Member(1L, "카프카", email, "password"))
                .isInstanceOf(DomainValidationException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    @DisplayName("비밀번호가 비어 있으면 예외가 발생한다")
    void create_blankPassword(String password) {
        assertThatThrownBy(() -> new Member(1L, "카프카", "kafka@roomescape.com", password))
                .isInstanceOf(DomainValidationException.class);
    }

    @Test
    @DisplayName("이름이 30자를 초과하면 예외가 발생한다")
    void create_tooLongName() {
        String tooLong = "가".repeat(31);

        assertThatThrownBy(() -> new Member(1L, tooLong, "kafka@roomescape.com", "password"))
                .isInstanceOf(DomainValidationException.class);
    }

    @Test
    @DisplayName("비밀번호가 일치하면 true를 반환한다")
    void hasPassword_match() {
        Member member = new Member(1L, "카프카", "kafka@roomescape.com", "password");

        assertThat(member.hasPassword("password")).isTrue();
    }

    @Test
    @DisplayName("비밀번호가 일치하지 않으면 false를 반환한다")
    void hasPassword_mismatch() {
        Member member = new Member(1L, "카프카", "kafka@roomescape.com", "password");

        assertThat(member.hasPassword("wrong")).isFalse();
    }
}