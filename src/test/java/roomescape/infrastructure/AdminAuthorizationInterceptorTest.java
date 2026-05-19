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
import roomescape.exception.UnauthorizedException;
import roomescape.service.AuthService;

class AdminAuthorizationInterceptorTest {

    private AuthService authService;
    private AdminAuthorizationInterceptor interceptor;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        interceptor = new AdminAuthorizationInterceptor(authService);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @Test
    void MANAGER_사용자면_통과한다() {
        User manager = new User("admin@test.com", Password.ofHashed("hash"), "관리자", Role.MANAGER).withId(1L);
        request.addHeader("Authorization", "Bearer token");
        given(authService.findUserByToken("token")).willReturn(manager);

        assertThat(interceptor.preHandle(request, response, new Object())).isTrue();
    }

    @Test
    void MEMBER_사용자면_UnauthorizedException() {
        User member = new User("brown@test.com", Password.ofHashed("hash"), "브라운", Role.MEMBER).withId(2L);
        request.addHeader("Authorization", "Bearer token");
        given(authService.findUserByToken("token")).willReturn(member);

        assertThatThrownBy(() -> interceptor.preHandle(request, response, new Object()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void 토큰이_없으면_UnauthenticatedException() {
        assertThatThrownBy(() -> interceptor.preHandle(request, response, new Object()))
                .isInstanceOf(UnauthenticatedException.class);
    }
}