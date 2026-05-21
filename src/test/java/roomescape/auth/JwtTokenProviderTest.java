package roomescape.auth;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import roomescape.member.domain.Member;
import roomescape.member.domain.Role;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private static final String SECRET = "roomescape-super-secret-key-for-jwt-must-be-long-enough-256bit";

    @Test
    void 토큰을_생성하고_파싱하면_회원_정보가_복원된다() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 3600000L);
        Member member = new Member(1L, "어셔", "asher@test.com", "1234", Role.NORMAL, null);

        String token = provider.createToken(member);
        Claims claims = provider.parseClaims(token);

        assertThat(claims.getSubject()).isEqualTo("1");
        assertThat(claims.get("name")).isEqualTo("어셔");
        assertThat(claims.get("email")).isEqualTo("asher@test.com");
        assertThat(claims.get("role")).isEqualTo("NORMAL");
        assertThat(claims.get("storeId")).isNull();
    }

    @Test
    void 매니저는_토큰_클레임에_storeId가_포함된다() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 3600000L);
        Member manager = new Member(2L, "어셔", "admin@test.com", "1234", Role.ADMIN, 1L);

        String token = provider.createToken(manager);
        Claims claims = provider.parseClaims(token);

        assertThat(claims.get("role")).isEqualTo("ADMIN");
        assertThat(claims.get("storeId", Number.class).longValue()).isEqualTo(1L);
    }
}
