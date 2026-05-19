package roomescape.user.domain.repository;

import roomescape.user.domain.User;

public interface UserRepository {
    User save(User user);
    boolean existsByUsername(String username);
}
