package roomescape.member.service;

import org.springframework.stereotype.Service;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;
import roomescape.member.dto.SignupRequest;
import roomescape.member.repository.MemberRepository;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public Member signup(SignupRequest request) {
        if (memberRepository.findByEmail(request.email()).isPresent()) {
            throw new BusinessException(ErrorCode.MEMBER_EMAIL_DUPLICATE);
        }
        Member member = new Member(
                null,
                request.name(),
                request.email(),
                request.password(),
                Role.NORMAL,
                null
        );
        return memberRepository.save(member)
                .orElseThrow(() -> new IllegalStateException("회원 저장에 실패했습니다."));
    }
}
