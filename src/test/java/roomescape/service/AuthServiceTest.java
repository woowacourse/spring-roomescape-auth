package roomescape.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import roomescape.auth.JwtTokenProvider;
import roomescape.auth.LoginMember;
import roomescape.auth.exception.AuthenticationException;
import roomescape.domain.Member;
import roomescape.repository.MemberRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private MemberRepository memberRepository;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("이메일과 비밀번호가 일치하면 토큰을 발급한다")
    void login_success() {
        Member member = new Member(1L, "카프카", "kafka@roomescape.com", "password");
        given(memberRepository.findByEmail("kafka@roomescape.com")).willReturn(Optional.of(member));
        given(jwtTokenProvider.createToken(LoginMember.from(member))).willReturn("issued-token");

        String token = authService.login("kafka@roomescape.com", "password");

        assertThat(token).isEqualTo("issued-token");
    }

    @Test
    @DisplayName("존재하지 않는 이메일이면 AuthenticationException이 발생한다")
    void login_unknownEmail() {
        given(memberRepository.findByEmail("none@roomescape.com")).willReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login("none@roomescape.com", "password"))
                .isInstanceOf(AuthenticationException.class);
    }

    @Test
    @DisplayName("비밀번호가 일치하지 않으면 AuthenticationException이 발생한다")
    void login_wrongPassword() {
        Member member = new Member(1L, "카프카", "kafka@roomescape.com", "password");
        given(memberRepository.findByEmail("kafka@roomescape.com")).willReturn(Optional.of(member));

        assertThatThrownBy(() -> authService.login("kafka@roomescape.com", "wrong"))
                .isInstanceOf(AuthenticationException.class);
    }
}