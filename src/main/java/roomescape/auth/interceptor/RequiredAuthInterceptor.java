package roomescape.auth.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import roomescape.common.exception.DomainException;

import static roomescape.auth.domain.LoginMemberInfo.LOGIN_MEMBER_INFO;
import static roomescape.auth.exception.AuthErrorCode.AUTHENTICATION_ERROR;

@Component
public class RequiredAuthInterceptor implements HandlerInterceptor {
    public static final String AUTH_EXCEPTION = "authException";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (request.getAttribute(LOGIN_MEMBER_INFO) != null) {
            return true;
        }

        DomainException authException = (DomainException) request.getAttribute(AUTH_EXCEPTION);
        if (authException != null) {
            throw authException;
        }

        throw new DomainException(AUTHENTICATION_ERROR);
    }
}
