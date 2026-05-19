package roomescape.auth;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class CookieTokenExtractorTest {

    private final CookieTokenExtractor extractor = new CookieTokenExtractor();

    @Test
    @DisplayName("token 쿠키가 있으면 그 값을 추출한다")
    void extract_present() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("token", "issued-token"));

        assertThat(extractor.extract(request)).contains("issued-token");
    }

    @Test
    @DisplayName("쿠키가 전혀 없으면 빈 값을 반환한다")
    void extract_noCookies() {
        assertThat(extractor.extract(new MockHttpServletRequest())).isEmpty();
    }

    @Test
    @DisplayName("token 쿠키가 없으면 빈 값을 반환한다")
    void extract_otherCookieOnly() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("other", "value"));

        assertThat(extractor.extract(request)).isEmpty();
    }
}
