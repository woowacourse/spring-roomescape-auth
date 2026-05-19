package roomescape.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    private static final String sessionKey = "sessionKey";

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        HttpSession session = request.getSession(false);
        if (session == null ||
                session.getAttribute(sessionKey) == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        return true;
    }
}
