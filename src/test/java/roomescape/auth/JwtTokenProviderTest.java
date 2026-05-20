package roomescape.auth;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    @Test
    void 토큰을_생성하고_파싱하면_회원_정보가_복원된다() {
        JwtTokenProvider provider = new JwtTokenProvider(
                "roomescape-super-secret-key-for-jwt-must-be-long-enough-256bit",
                3600000L);
        Member member = new Member(1L, "어셔", "asher@test.com", "1234", Role.NORMAL);

        String token = provider.createToken(member);
        Claims claims = provider.parseClaims(token);

        assertThat(claims.getSubject()).isEqualTo("1");
        assertThat(claims.get("name")).isEqualTo("어셔");
        assertThat(claims.get("email")).isEqualTo("asher@test.com");
        assertThat(claims.get("role")).isEqualTo("NORMAL");
    }
}
