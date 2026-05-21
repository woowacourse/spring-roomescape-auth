package roomescape.auth;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import roomescape.auth.dto.LoginMemberInfo;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;

@Component
public class ManagerAuthorizationInterceptor implements HandlerInterceptor {

    private final AuthorizationExtractor authorizationExtractor;
    private final JwtTokenProvider jwtTokenProvider;

    public ManagerAuthorizationInterceptor(AuthorizationExtractor authorizationExtractor,
                                           JwtTokenProvider jwtTokenProvider) {
        this.authorizationExtractor = authorizationExtractor;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        String token = authorizationExtractor.extract(request);
        if (token == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        Claims claims = jwtTokenProvider.parseClaims(token);
        LoginMemberInfo member = LoginMemberInfo.from(claims);
        if (!member.isManager()) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        return true;
    }
}
