package roomescape.user.application.dto;

import roomescape.user.domain.User;

public record UserResult(
        String username,
        String password
) {
    public static UserResult from(User user) {
        return new UserResult(user.getUsername(), user.getPassword());
    }
}
