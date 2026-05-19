package roomescape.repository;

import roomescape.domain.User;

public interface UserRepository {

    Long save(User user);

    boolean existsByUsername(String username);
}
