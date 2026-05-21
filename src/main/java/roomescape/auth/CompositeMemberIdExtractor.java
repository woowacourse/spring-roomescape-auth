package roomescape.auth;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class CompositeMemberIdExtractor {

    private final List<MemberIdExtractor> extractors;

    public CompositeMemberIdExtractor(TokenMemberIdExtractor tokenExtractor,
            SessionMemberIdExtractor sessionExtractor) {
        this.extractors = List.of(tokenExtractor, sessionExtractor);
    }

    public Optional<Long> extract(HttpServletRequest request) {
        return extractors.stream()
                .map(extractor -> extractor.extract(request))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .findFirst();
    }
}
