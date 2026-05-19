package roomescape.user.presentation.dto;

import roomescape.user.application.dto.UserResult;

public record UserResponse(
        String username,
        String password
) {
    public static UserResponse from(UserResult joinResult) {
        return new UserResponse(joinResult.username(), joinResult.password());
    }
}
