package roomescape.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import roomescape.domain.User;
import roomescape.exception.ForbiddenException;
import roomescape.repository.StoreDao;

@Component
@RequiredArgsConstructor
public class AdminInterceptor implements HandlerInterceptor {

    private final StoreDao storeDao;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        User loginUser = (User) request.getAttribute("loginUser");
        if (loginUser.isAdmin()) {
            return true;
        }
        boolean isStoreManager = storeDao.findByManagerId(loginUser.id()).isPresent();
        if (!isStoreManager) {
            throw new ForbiddenException("관리자 권한이 필요합니다.");
        }
        return true;
    }
}
