package roomescape.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import roomescape.domain.Password;
import roomescape.domain.Role;
import roomescape.domain.User;
import roomescape.exception.UnauthenticatedException;
import roomescape.service.AuthService;

class LoginCheckInterceptorTest {

    private AuthService authService;
    private LoginCheckInterceptor interceptor;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        interceptor = new LoginCheckInterceptor(authService);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @Test
    void 유효한_토큰이면_통과하고_사용자를_request에_저장한다() {
        User user = new User("brown@test.com", Password.ofHashed("hash"), "브라운", Role.MEMBER).withId(1L);
        request.addHeader("Authorization", "Bearer valid-token");
        given(authService.findUserByToken("valid-token")).willReturn(user);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertThat(result).isTrue();
        assertThat(request.getAttribute(LoginCheckInterceptor.LOGIN_USER)).isEqualTo(user);
    }

    @Test
    void 토큰이_없으면_UnauthenticatedException() {
        assertThatThrownBy(() -> interceptor.preHandle(request, response, new Object()))
                .isInstanceOf(UnauthenticatedException.class);
    }

    @Test
    void 토큰이_유효하지_않으면_UnauthenticatedException() {
        request.addHeader("Authorization", "Bearer bad-token");
        given(authService.findUserByToken("bad-token")).willThrow(new RuntimeException("invalid"));

        assertThatThrownBy(() -> interceptor.preHandle(request, response, new Object()))
                .isInstanceOf(UnauthenticatedException.class);
    }
}