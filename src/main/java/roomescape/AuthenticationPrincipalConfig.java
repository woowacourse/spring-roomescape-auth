package roomescape;

import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import roomescape.repository.MemberRepository;

@Configuration
public class AuthenticationPrincipalConfig implements WebMvcConfigurer {

    private final MemberRepository memberRepository;
    private final TokenProvider tokenProvider;

    public AuthenticationPrincipalConfig(MemberRepository memberRepository,
            TokenProvider tokenProvider) {
        this.memberRepository = memberRepository;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginCheckInterceptor(tokenProvider))
                .addPathPatterns("/api/reservations", "/api/reservations/**")
                .excludePathPatterns(
                        "/api/reservations/booked-times"
                );
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new LoginMemberArgumentResolver(memberRepository, tokenProvider));
    }
}
