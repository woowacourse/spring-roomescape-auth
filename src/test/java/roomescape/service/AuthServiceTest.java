package roomescape.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import roomescape.controller.dto.LoginRequest;
import roomescape.domain.Member;
import roomescape.exception.AuthenticationException;
import roomescape.repository.MemberRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @InjectMocks
    private AuthService authService;

    @Mock
    private MemberRepository memberRepository;

    @Test
    void 올바른_이메일과_비밀번호이면_회원을_반환한다() {
        Member member = Member.of(2L, "아이큐", "iq@roomescape.com", "iqpass", "USER");
        given(memberRepository.findByEmail("iq@roomescape.com")).willReturn(Optional.of(member));

        Member result = authService.login(new LoginRequest("iq@roomescape.com", "iqpass"));

        assertThat(result.getId()).isEqualTo(2L);
    }

    @Test
    void 비밀번호가_틀리면_AuthenticationException이_발생한다() {
        Member member = Member.of(2L, "아이큐", "iq@roomescape.com", "iqpass", "USER");
        given(memberRepository.findByEmail("iq@roomescape.com")).willReturn(Optional.of(member));

        assertThatThrownBy(() -> authService.login(new LoginRequest("iq@roomescape.com", "wrong")))
                .isInstanceOf(AuthenticationException.class)
                .hasMessage("이메일 또는 비밀번호가 올바르지 않습니다.");
    }

    @Test
    void 존재하지_않는_이메일이면_AuthenticationException이_발생한다() {
        given(memberRepository.findByEmail("nobody@roomescape.com")).willReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody@roomescape.com", "x")))
                .isInstanceOf(AuthenticationException.class)
                .hasMessage("이메일 또는 비밀번호가 올바르지 않습니다.");
    }

    @Test
    void 이메일이_비어있으면_IllegalArgumentException이_발생한다() {
        assertThatThrownBy(() -> authService.login(new LoginRequest("", "iqpass")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 비밀번호가_비어있으면_IllegalArgumentException이_발생한다() {
        assertThatThrownBy(() -> authService.login(new LoginRequest("iq@roomescape.com", "")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 로그인된_사용자_조회시_세션값이_null이면_AuthenticationException이_발생한다() {
        assertThatThrownBy(() -> authService.findLoggedInMember(null))
                .isInstanceOf(AuthenticationException.class)
                .hasMessage("로그인이 필요합니다.");
    }
}
