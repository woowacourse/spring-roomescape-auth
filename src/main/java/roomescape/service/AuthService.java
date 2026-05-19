package roomescape.service;

import org.springframework.stereotype.Service;
import roomescape.auth.JwtTokenProvider;
import roomescape.auth.LoginMember;
import roomescape.auth.exception.AuthenticationException;
import roomescape.domain.Member;
import roomescape.repository.MemberRepository;

@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS_MESSAGE = "이메일 또는 비밀번호가 올바르지 않습니다.";

    private final MemberRepository memberRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(MemberRepository memberRepository, JwtTokenProvider jwtTokenProvider) {
        this.memberRepository = memberRepository;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public String login(String email, String password) {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException(INVALID_CREDENTIALS_MESSAGE));
        if (!member.hasPassword(password)) {
            throw new AuthenticationException(INVALID_CREDENTIALS_MESSAGE);
        }
        return jwtTokenProvider.createToken(LoginMember.from(member));
    }
}
