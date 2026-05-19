package roomescape.service;

import org.springframework.stereotype.Service;
import roomescape.controller.dto.LoginRequest;
import roomescape.domain.Member;
import roomescape.exception.AuthenticationException;
import roomescape.repository.MemberRepository;

@Service
public class AuthService {
    private static final String INVALID_CREDENTIALS = "이메일 또는 비밀번호가 올바르지 않습니다.";
    private static final String LOGIN_REQUIRED = "로그인이 필요합니다.";
    private static final String EMAIL_REQUIRED = "이메일을 입력해주세요.";
    private static final String PASSWORD_REQUIRED = "비밀번호를 입력해주세요.";

    private final MemberRepository memberRepository;

    public AuthService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public Member login(LoginRequest request) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException(EMAIL_REQUIRED);
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException(PASSWORD_REQUIRED);
        }
        Member member = memberRepository.findByEmail(request.getEmail().strip())
                .orElseThrow(() -> new AuthenticationException(INVALID_CREDENTIALS));
        if (!member.matchesPassword(request.getPassword())) {
            throw new AuthenticationException(INVALID_CREDENTIALS);
        }
        return member;
    }

    public Member findLoggedInMember(Long memberId) {
        if (memberId == null) {
            throw new AuthenticationException(LOGIN_REQUIRED);
        }
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new AuthenticationException(LOGIN_REQUIRED));
    }
}
