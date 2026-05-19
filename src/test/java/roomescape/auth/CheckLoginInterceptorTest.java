package roomescape.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import roomescape.auth.exception.AuthenticationException;

class CheckLoginInterceptorTest {

    private static final String SECRET = "test-secret-key-test-secret-key-test-secret-key";

    private final JwtTokenProvider tokenProvider = new JwtTokenProvider(SECRET, 3_600_000L);
    private final CheckLoginInterceptor interceptor =
            new CheckLoginInterceptor(new CookieTokenExtractor(), tokenProvider);

    @Test
    @DisplayName("유효한 토큰 쿠키가 있으면 요청을 통과시킨다")
    void preHandle_validToken() {
        String token = tokenProvider.createToken(new LoginMember(1L, "카프카", "kafka@roomescape.com"));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("token", token));

        boolean result = interceptor.preHandle(request, new MockHttpServletResponse(), new Object());

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("토큰 쿠키가 없으면 AuthenticationException이 발생한다")
    void preHandle_noToken() {
        assertThatThrownBy(() -> interceptor.preHandle(
                new MockHttpServletRequest(), new MockHttpServletResponse(), new Object()))
                .isInstanceOf(AuthenticationException.class);
    }

    @Test
    @DisplayName("유효하지 않은 토큰이면 AuthenticationException이 발생한다")
    void preHandle_invalidToken() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("token", "garbage"));

        assertThatThrownBy(() -> interceptor.preHandle(
                request, new MockHttpServletResponse(), new Object()))
                .isInstanceOf(AuthenticationException.class);
    }
}
