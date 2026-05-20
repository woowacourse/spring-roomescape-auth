package roomescape;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;
import roomescape.exception.UnauthorizedException;

public class LoginCheckInterceptor implements HandlerInterceptor {

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String LOGIN_MEMBER_ID = "loginMemberId";

    private final TokenProvider tokenProvider;

    public LoginCheckInterceptor(TokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {
        String authorizationHeader = request.getHeader(AUTHORIZATION_HEADER);
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter()
                    .write("""
                            {"code":"UNAUTHORIZED","message":"인증되지 않은 사용자 입니다."}
                            """);
            return false;
        }

        try {
            String token = authorizationHeader.substring(BEARER_PREFIX.length());
            String memberId = tokenProvider.extractMemberId(token);
            request.setAttribute(LOGIN_MEMBER_ID, memberId);
        } catch (UnauthorizedException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter()
                    .write("""
                            {"code":"UNAUTHORIZED","message":"인증되지 않은 사용자 입니다."}
                            """);
            return false;
        }
        return true;
    }
}
