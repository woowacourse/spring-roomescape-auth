package roomescape.infrastructure;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import roomescape.domain.Role;
import roomescape.domain.User;
import roomescape.exception.UnauthenticatedException;
import roomescape.exception.UnauthorizedException;
import roomescape.service.AuthService;

@Component
public class AdminAuthorizationInterceptor implements HandlerInterceptor {

    private final AuthorizationExtractor<String> authorizationExtractor = new BearerAuthorizationExtractor();
    private final AuthService authService;

    public AdminAuthorizationInterceptor(AuthService authService) {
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
        User user;
        try {
            user = authService.findUserByToken(token);
        } catch (Exception e) {
            throw new UnauthenticatedException();
        }
        if (user.getRole() != Role.MANAGER) {
            throw new UnauthorizedException();
        }
        return true;
    }
}
