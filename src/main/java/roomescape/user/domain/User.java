package roomescape.user.domain;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class User {

    private final Long id;
    private final String username;
    private final String password;

    public User withId(Long id) {
        return User.builder()
                .id(id)
                .username(username)
                .password(password)
                .build();
    }
}
