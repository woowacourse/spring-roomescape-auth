package roomescape.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import roomescape.global.exception.BusinessException;
import roomescape.global.exception.ErrorCode;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    private final AuthorizationExtractor authorizationExtractor;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthenticationInterceptor(AuthorizationExtractor authorizationExtractor, JwtTokenProvider jwtTokenProvider) {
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
        jwtTokenProvider.parseClaims(token);   // 검증 (위변조/만료 시 예외)
        return true;
    }
}
