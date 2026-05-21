package roomescape.auth.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import roomescape.auth.JwtTokenProvider;
import roomescape.auth.dto.LoginRequest;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;
import roomescape.member.repository.MemberRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    @Test
    void 이메일과_비밀번호가_일치하면_토큰을_반환한다() {
        // given
        Member member = new Member(1L, "어셔", "dleck28@gmail.com", "1234", Role.NORMAL, null);
        when(memberRepository.findByEmail(any())).thenReturn(Optional.of(member));
        when(jwtTokenProvider.createToken(member)).thenReturn("generated.jwt.token");

        // when
        String result = authService.login(new LoginRequest("dleck28@gmail.com", "1234"));

        // then
        assertThat(result).isEqualTo("generated.jwt.token");
    }

    @Test
    void 존재하지_않는_이메일이라면_LOGIN_FAILED를_반환한다() {
        // given
        when(memberRepository.findByEmail(any())).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> authService.login(new LoginRequest("not@test.com", "1234")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.LOGIN_FAILED);
    }

    @Test
    void 비밀번호가_일치하지_않으면_LOGIN_FAILED를_반환한다() {
        // given
        Member member = new Member(1L, "어셔", "dleck28@gmail.com", "1234", Role.NORMAL, null);
        when(memberRepository.findByEmail(any())).thenReturn(Optional.of(member));

        // when & then
        assertThatThrownBy(() -> authService.login(new LoginRequest("dleck28@gmail.com", "notpassword")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.LOGIN_FAILED);
    }
}
