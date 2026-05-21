package roomescape.member.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberTest {

    @Test
    void 유효한_값으로_멤버를_생성하면_필드가_저장된다() {
        // when
        Member member = new Member(1L, "어셔", "dleck28@gmail.com", "1234", Role.NORMAL, null);

        // then
        assertThat(member.getName()).isEqualTo("어셔");
        assertThat(member.getEmail()).isEqualTo("dleck28@gmail.com");
        assertThat(member.getPassword()).isEqualTo("1234");
        assertThat(member.getRole()).isEqualTo(Role.NORMAL);
        assertThat(member.getStoreId()).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    void 이메일이_빈_문자열이거나_null이면_예외가_발생한다(String email) {
        assertThatThrownBy(() -> new Member(1L, "어셔", email, "1234", Role.NORMAL, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("이메일은 비어있을 수 없습니다.");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void 이름이_빈_문자열이거나_null이면_예외가_발생한다(String name) {
        assertThatThrownBy(() -> new Member(1L, name, "dleck28@gmail.com", "1234", Role.NORMAL, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("이름은 비어있을 수 없습니다.");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void 비밀번호가_빈_문자열이거나_null이면_예외가_발생한다(String password) {
        assertThatThrownBy(() -> new Member(1L, "어셔", "dleck28@gmail.com", password, Role.NORMAL, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("비밀번호는 비어있을 수 없습니다.");
    }

    @Test
    void 역할이_null이면_예외가_발생한다() {
        assertThatThrownBy(() -> new Member(1L, "어셔", "dleck28@gmail.com", "1234", null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("회원 권한은 비어있을 수 없습니다.");
    }

    @Test
    void ADMIN_역할이면_isAdmin은_true를_반환한다() {
        Member admin = new Member(1L, "관리자", "admin@test.com", "1234", Role.ADMIN, 1L);

        assertThat(admin.isAdmin()).isTrue();
    }

    @Test
    void NORMAL_역할이면_isAdmin은_false를_반환한다() {
        Member normal = new Member(1L, "어셔", "test@test.com", "1234", Role.NORMAL, null);

        assertThat(normal.isAdmin()).isFalse();
    }

    @Test
    void ADMIN_역할인데_매장이_없으면_예외가_발생한다() {
        assertThatThrownBy(() -> new Member(1L, "관리자", "admin@test.com", "1234", Role.ADMIN, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("매니저는 소속 매장이 있어야 합니다.");
    }

    @Test
    void isManagerOf는_자기_매장이면_true_아니면_false() {
        Member manager = new Member(1L, "관리자", "admin@test.com", "1234", Role.ADMIN, 1L);

        assertThat(manager.isManagerOf(1L)).isTrue();
        assertThat(manager.isManagerOf(2L)).isFalse();
    }

    @Test
    void NORMAL_사용자는_어떤_매장의_매니저도_아니다() {
        Member normal = new Member(1L, "일반", "user@test.com", "1234", Role.NORMAL, null);

        assertThat(normal.isManagerOf(1L)).isFalse();
    }
}
