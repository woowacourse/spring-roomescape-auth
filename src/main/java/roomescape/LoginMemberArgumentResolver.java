package roomescape;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import roomescape.domain.Member;
import roomescape.exception.UnauthorizedException;
import roomescape.repository.MemberRepository;

public class LoginMemberArgumentResolver implements HandlerMethodArgumentResolver {

    private final MemberRepository memberRepository;
    private final TokenProvider tokenProvider;

    public LoginMemberArgumentResolver(MemberRepository memberRepository,
            TokenProvider tokenProvider) {
        this.memberRepository = memberRepository;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        boolean hasAnnotation = parameter.hasParameterAnnotation(LoginMember.class);
        boolean isMemberType = Member.class.isAssignableFrom(parameter.getParameterType());
        return hasAnnotation && isMemberType;
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory
    ) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        Object memberId = request.getAttribute(LoginCheckInterceptor.LOGIN_MEMBER_ID);
        if (memberId == null) {
            memberId = extractMemberIdFromAuthorizationHeader(request);
        }
        return memberRepository.findByMemberId(memberId.toString())
                .orElseThrow(UnauthorizedException::new);
    }

    private String extractMemberIdFromAuthorizationHeader(HttpServletRequest request) {
        String authorizationHeader = request.getHeader(LoginCheckInterceptor.AUTHORIZATION_HEADER);
        if (authorizationHeader == null
                || !authorizationHeader.startsWith(LoginCheckInterceptor.BEARER_PREFIX)) {
            throw new UnauthorizedException();
        }
        String token = authorizationHeader.substring(LoginCheckInterceptor.BEARER_PREFIX.length());
        return tokenProvider.extractMemberId(token);
    }
}
