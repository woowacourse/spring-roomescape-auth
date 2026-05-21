package roomescape.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class JwtTokenProviderTest {

    private static final String SECRET = "roomescape-auth-development-secret-please-override-in-production";
    private static final long ONE_HOUR = 3600_000L;

    private final JwtTokenProvider provider = new JwtTokenProvider(SECRET, ONE_HOUR);

    @Test
    void 토큰을_발급하고_회원_ID를_추출한다() {
        String token = provider.createToken(42L);

        Optional<Long> memberId = provider.extractMemberId(token);

        assertThat(memberId).contains(42L);
    }

    @Test
    void 위변조된_토큰은_추출에_실패한다() {
        String token = provider.createToken(42L) + "tampered";

        assertThat(provider.extractMemberId(token)).isEmpty();
    }

    @Test
    void 잘못된_시크릿으로_서명된_토큰은_추출에_실패한다() {
        JwtTokenProvider other = new JwtTokenProvider("another-very-long-secret-for-development-only-1234", ONE_HOUR);
        String token = other.createToken(42L);

        assertThat(provider.extractMemberId(token)).isEmpty();
    }

    @Test
    void 만료된_토큰은_추출에_실패한다() {
        JwtTokenProvider shortLived = new JwtTokenProvider(SECRET, 1L);
        String token = shortLived.createToken(42L);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertThat(shortLived.extractMemberId(token)).isEmpty();
    }

    @Test
    void null_토큰은_빈_결과를_반환한다() {
        assertThat(provider.extractMemberId(null)).isEmpty();
        assertThat(provider.extractMemberId("")).isEmpty();
    }
}
