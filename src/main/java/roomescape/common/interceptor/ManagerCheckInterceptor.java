package roomescape.common.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import roomescape.common.auth.JwtProvider;
import roomescape.domain.vo.Role;

public class ManagerCheckInterceptor extends AuthInterceptor {

    private final JwtProvider jwtProvider;

    public ManagerCheckInterceptor(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        String token = extractToken(request);
        Role role = jwtProvider.extractRole(token);

        if (!(role.isManager()) && !role.isAdmin()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }

        return true;
    }
}
