package roomescape.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import roomescape.auth.AuthenticationInterceptor;
import roomescape.auth.LoginMemberArgumentResolver;
import roomescape.auth.ManagerAuthorizationInterceptor;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginMemberArgumentResolver loginMemberArgumentResolver;
    private final AuthenticationInterceptor authenticationInterceptor;
    private final ManagerAuthorizationInterceptor managerAuthorizationInterceptor;

    public WebConfig(LoginMemberArgumentResolver loginMemberArgumentResolver,
                     AuthenticationInterceptor authenticationInterceptor,
                     ManagerAuthorizationInterceptor managerAuthorizationInterceptor) {
        this.loginMemberArgumentResolver = loginMemberArgumentResolver;
        this.authenticationInterceptor = authenticationInterceptor;
        this.managerAuthorizationInterceptor = managerAuthorizationInterceptor;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(loginMemberArgumentResolver);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authenticationInterceptor)
                .order(1)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/login", "/logout", "/members", "/themes", "/themes/**", "/times",
                        "/", "/*.html", "/admin/*.html",
                        "/css/**", "/js/**", "/images/**",
                        "/favicon.ico", "/h2-console/**", "/error"
                );

        registry.addInterceptor(managerAuthorizationInterceptor)
                .order(2)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/*.html");
    }
}
