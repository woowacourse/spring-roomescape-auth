package roomescape.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import roomescape.exception.AuthenticationException;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final String LOGIN_REQUIRED = "로그인이 필요합니다.";

    private final CompositeMemberIdExtractor memberIdExtractor;

    public AuthInterceptor(CompositeMemberIdExtractor memberIdExtractor) {
        this.memberIdExtractor = memberIdExtractor;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        if (!requiresAuth(handlerMethod)) {
            return true;
        }
        if (memberIdExtractor.extract(request).isEmpty()) {
            throw new AuthenticationException(LOGIN_REQUIRED);
        }
        return true;
    }

    private boolean requiresAuth(HandlerMethod handlerMethod) {
        if (handlerMethod.hasMethodAnnotation(AuthRequired.class)) {
            return true;
        }
        return handlerMethod.getBeanType().isAnnotationPresent(AuthRequired.class);
    }
}
