package roomescape.auth;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;

public interface MemberIdExtractor {
    Optional<Long> extract(HttpServletRequest request);
}
