package roomescape.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import roomescape.auth.exception.AuthenticationException;

@Component
public class CheckLoginInterceptor implements HandlerInterceptor {

    private final TokenExtractor tokenExtractor;
    private final JwtTokenProvider jwtTokenProvider;

    public CheckLoginInterceptor(TokenExtractor tokenExtractor, JwtTokenProvider jwtTokenProvider) {
        this.tokenExtractor = tokenExtractor;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = tokenExtractor.extract(request)
                .orElseThrow(() -> new AuthenticationException("로그인이 필요합니다."));
        
        try {
            LoginMember loginMember = jwtTokenProvider.getLoginMember(token);
            request.setAttribute("loginMember", loginMember);
            return true;
        } catch (Exception e) {
            throw new AuthenticationException("유효하지 않은 인증 정보입니다.");
        }
    }
}
