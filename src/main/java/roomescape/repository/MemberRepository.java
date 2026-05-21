package roomescape.repository;

import java.util.Optional;
import org.springframework.stereotype.Repository;
import roomescape.domain.Member;

public interface MemberRepository {

    Optional<Member> findByMemberId(String memberId);
}
