package roomescape.member.domain;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberTest {

    @Test
    void 유효한_값으로_멤버를_생성하면_필드가_저장된다() {
        // when
        Member member = new Member(1L, "어셔", "dleck28@gmail.com", "1234");

        // then
        assertThat(member.getName()).isEqualTo("어셔");
        assertThat(member.getEmail()).isEqualTo("dleck28@gmail.com");
        assertThat(member.getPassword()).isEqualTo("1234");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void 이메일이_빈_문자열이거나_null이면_예외가_발생한다(String email) {
        // when & then
        assertThatThrownBy(() -> new Member(1L, "어셔", email, "1234"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("이메일은 비어있을 수 없습니다.");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void 이름이_빈_문자열이거나_null이면_예외가_발생한다(String name) {
        // when & then
        assertThatThrownBy(() -> new Member(1L, name, "dleck28@gmail.com", "1234"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("이름은 비어있을 수 없습니다.");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void 비밀번호가_빈_문자열이거나_null이면_예외가_발생한다(String password) {
        // when & then
        assertThatThrownBy(() -> new Member(1L, "어셔", "dleck28@gmail.com", password))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("비밀번호는 비어있을 수 없습니다.");
    }
}
