package roomescape.member.repository;

import java.util.Optional;
import roomescape.member.Member;

public interface MemberRepository {

    Optional<Member> findById(Long id);

    Optional<Member> findByEmail(String email);
}
