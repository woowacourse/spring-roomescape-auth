package roomescape.member.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;
import roomescape.member.dto.SignupRequest;
import roomescape.member.repository.MemberRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    void 회원_가입_요청을_받으면_NORMAL_권한으로_회원을_저장하고_반환한다() {
        // given
        SignupRequest request = new SignupRequest("new@test.com", "1234", "신규");
        Member saved = new Member(1L, "신규", "new@test.com", "1234", Role.NORMAL, null);
        when(memberRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(memberRepository.save(any(Member.class))).thenReturn(Optional.of(saved));

        // when
        Member result = memberService.signup(request);

        // then
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("new@test.com");
        assertThat(result.getName()).isEqualTo("신규");
        assertThat(result.getRole()).isEqualTo(Role.NORMAL);
        verify(memberRepository).save(any(Member.class));
    }

    @Test
    void 이메일이_이미_존재하면_MEMBER_EMAIL_DUPLICATE_예외를_던지고_저장하지_않는다() {
        // given
        SignupRequest request = new SignupRequest("exist@test.com", "1234", "기존");
        Member existing = new Member(1L, "기존", "exist@test.com", "1234", Role.NORMAL, null);
        when(memberRepository.findByEmail(any())).thenReturn(Optional.of(existing));

        // when & then
        assertThatThrownBy(() -> memberService.signup(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.MEMBER_EMAIL_DUPLICATE);

        verify(memberRepository, never()).save(any());
    }
}
