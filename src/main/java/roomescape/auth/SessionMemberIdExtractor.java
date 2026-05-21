package roomescape.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class SessionMemberIdExtractor implements MemberIdExtractor {

    @Override
    public Optional<Long> extract(HttpServletRequest request) {
        if (request == null) {
            return Optional.empty();
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            return Optional.empty();
        }
        Object value = session.getAttribute(SessionConstants.LOGIN_MEMBER_ID);
        if (value instanceof Long memberId) {
            return Optional.of(memberId);
        }
        return Optional.empty();
    }
}
