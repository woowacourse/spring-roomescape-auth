package roomescape.infrastructure;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import roomescape.domain.User;
import roomescape.exception.UnauthenticatedException;
import roomescape.service.AuthService;

@Component
public class LoginCheckInterceptor implements HandlerInterceptor {

    public static final String LOGIN_USER = "loginUser";

    private final AuthorizationExtractor<String> authorizationExtractor = new BearerAuthorizationExtractor();
    private final AuthService authService;

    public LoginCheckInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) {
        String token = authorizationExtractor.extract(request);
        if (token == null) {
            throw new UnauthenticatedException();
        }
        try {
            User user = authService.findUserByToken(token);
            request.setAttribute(LOGIN_USER, user);
            return true;
        } catch (Exception e) {
            throw new UnauthenticatedException();
        }
    }
}
