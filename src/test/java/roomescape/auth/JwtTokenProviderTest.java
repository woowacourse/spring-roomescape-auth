package roomescape.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import roomescape.exception.UnauthorizedException;

class JwtTokenProviderTest {

    private static final String SECRET = "woowa-roomescape-secret-key-at-least-32-bytes-long-please";

    private final JwtTokenProvider provider = new JwtTokenProvider(SECRET, 3600000L);

    @Test
    void 토큰_발급과_검증_라운드트립() {
        Long memberId = 1L;

        String token = provider.issue(memberId);
        Long parsed = provider.parseMemberId(token);

        assertThat(parsed).isEqualTo(memberId);
    }

    @Test
    void 변조된_토큰_검증_실패() {
        String token = provider.issue(1L) + "tampered";

        assertThatThrownBy(() -> provider.parseMemberId(token))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void 만료된_토큰_검증_실패() {
        JwtTokenProvider shortLived = new JwtTokenProvider(SECRET, -1L);
        String expiredToken = shortLived.issue(1L);

        assertThatThrownBy(() -> shortLived.parseMemberId(expiredToken))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("만료");
    }
}
