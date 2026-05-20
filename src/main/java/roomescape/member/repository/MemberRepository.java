package roomescape.member.repository;

import java.util.Optional;
import roomescape.member.Member;

public interface MemberRepository {
    Member save(Member member);

    Optional<Member> findById(Long id);

    Optional<Member> findByEmail(String email);

    Optional<Member> findByName(String name);
}
