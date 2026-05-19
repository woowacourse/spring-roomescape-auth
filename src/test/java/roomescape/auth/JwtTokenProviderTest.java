package roomescape.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JwtTokenProviderTest {

    private static final String SECRET = "test-secret-key-test-secret-key-test-secret-key";

    private final JwtTokenProvider tokenProvider = new JwtTokenProvider(SECRET, 3_600_000L);

    @Test
    @DisplayName("발급한 토큰에서 회원 id를 다시 꺼낼 수 있다")
    void createAndRead() {
        String token = tokenProvider.createToken(42L);

        assertThat(tokenProvider.getMemberId(token)).isEqualTo(42L);
    }

    @Test
    @DisplayName("유효한 토큰이면 isValid가 true를 반환한다")
    void isValid_true() {
        String token = tokenProvider.createToken(1L);

        assertThat(tokenProvider.isValid(token)).isTrue();
    }

    @Test
    @DisplayName("형식이 잘못된 토큰이면 isValid가 false를 반환한다")
    void isValid_malformed() {
        assertThat(tokenProvider.isValid("not-a-jwt")).isFalse();
        assertThat(tokenProvider.isValid("")).isFalse();
    }

    @Test
    @DisplayName("다른 비밀키로 서명된 토큰은 검증에 실패한다")
    void isValid_otherKey() {
        JwtTokenProvider otherProvider = new JwtTokenProvider(
                "another-secret-another-secret-another-secret", 3_600_000L);
        String token = otherProvider.createToken(1L);

        assertThat(tokenProvider.isValid(token)).isFalse();
    }

    @Test
    @DisplayName("만료된 토큰은 검증에 실패한다")
    void isValid_expired() {
        JwtTokenProvider expiredProvider = new JwtTokenProvider(SECRET, -1_000L);
        String token = expiredProvider.createToken(1L);

        assertThat(tokenProvider.isValid(token)).isFalse();
    }
}